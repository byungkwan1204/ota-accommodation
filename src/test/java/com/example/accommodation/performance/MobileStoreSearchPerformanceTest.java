package com.example.accommodation.performance;

import com.example.accommodation.controller.mobile.request.MobileStoreListRequest;
import com.example.accommodation.controller.mobile.response.MobileStoreListResponse;
import com.example.accommodation.domain.Inventory;
import com.example.accommodation.domain.RatePlan;
import com.example.accommodation.domain.Room;
import com.example.accommodation.domain.SaleType;
import com.example.accommodation.domain.Store;
import com.example.accommodation.repository.InventoryCommandRepository;
import com.example.accommodation.repository.RatePlanCommandRepository;
import com.example.accommodation.repository.RoomCommandRepository;
import com.example.accommodation.repository.StoreCommandRepository;
import com.example.accommodation.service.mobile.MobileStoreService;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest(properties = {
        "spring.task.scheduling.enabled=false"
})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MobileStoreSearchPerformanceTest {

    private static final int STORE_COUNT = 100;
    private static final int ROOMS_PER_STORE = 5;
    private static final int RATE_PLANS_PER_ROOM = 2;
    private static final int INVENTORIES_PER_RATE_PLAN = 20;
    private static final int SEQUENTIAL_ITERATIONS = 100;
    private static final int CONCURRENT_REQUESTS = 30;

    @Autowired
    private MobileStoreService mobileStoreService;

    @Autowired
    private StoreCommandRepository storeCommandRepository;

    @Autowired
    private RoomCommandRepository roomCommandRepository;

    @Autowired
    private RatePlanCommandRepository ratePlanCommandRepository;

    @Autowired
    private InventoryCommandRepository inventoryCommandRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private TransactionTemplate transactionTemplate;

    private MobileStoreListRequest request;

    @BeforeAll
    void setUp() {
        // 실DB 부하 테스트용 숙소/객실/요금제/인벤토리 데이터를 적재한다.
        createPerformanceFixtures();

        this.request = new MobileStoreListRequest(
                "서울",
                LocalDate.of(2026, 4, 1),
                LocalDate.of(2026, 4, 3),
                2,
                null,
                STORE_COUNT
        );
    }

    @Test
    void 실제_DB_기준_모바일_숙소_목록_조회_성능을_측정한다() throws Exception {
        for (int i = 0; i < 20; i++) {
            mobileStoreService.findStores(request);
        }

        long sequentialStart = System.nanoTime();
        for (int i = 0; i < SEQUENTIAL_ITERATIONS; i++) {
            MobileStoreListResponse response = mobileStoreService.findStores(request);
            if (response.stores().size() != STORE_COUNT) {
                throw new IllegalStateException("실DB 성능 측정용 응답 크기가 올바르지 않습니다.");
            }
        }
        long sequentialElapsedNanos = System.nanoTime() - sequentialStart;

        try (var executor = Executors.newFixedThreadPool(16)) {
            List<Callable<Long>> tasks = new ArrayList<>();
            for (int i = 0; i < CONCURRENT_REQUESTS; i++) {
                tasks.add(() -> {
                    long start = System.nanoTime();
                    MobileStoreListResponse response = mobileStoreService.findStores(request);
                    if (response.stores().size() != STORE_COUNT) {
                        throw new IllegalStateException("실DB 동시성 성능 측정용 응답 크기가 올바르지 않습니다.");
                    }
                    return System.nanoTime() - start;
                });
            }

            List<Future<Long>> futures = executor.invokeAll(tasks);
            long totalConcurrentNanos = 0L;
            long maxConcurrentNanos = 0L;

            for (Future<Long> future : futures) {
                long elapsed = future.get();
                totalConcurrentNanos += elapsed;
                maxConcurrentNanos = Math.max(maxConcurrentNanos, elapsed);
            }

            double sequentialAverageMillis =
                    (sequentialElapsedNanos / 1_000_000.0) / SEQUENTIAL_ITERATIONS;
            double sequentialThroughputPerSec =
                    SEQUENTIAL_ITERATIONS / (sequentialElapsedNanos / 1_000_000_000.0);
            double concurrentAverageMillis =
                    (totalConcurrentNanos / 1_000_000.0) / CONCURRENT_REQUESTS;
            double concurrentMaxMillis = maxConcurrentNanos / 1_000_000.0;

            System.out.printf(
                    "PERF_DB_RESULT sequentialAvgMs=%.3f sequentialThroughputPerSec=%.2f concurrentAvgMs=%.3f concurrentMaxMs=%.3f storeCount=%d roomCount=%d inventoryCount=%d ratePlanCount=%d%n",
                    sequentialAverageMillis,
                    sequentialThroughputPerSec,
                    concurrentAverageMillis,
                    concurrentMaxMillis,
                    STORE_COUNT,
                    STORE_COUNT * ROOMS_PER_STORE,
                    STORE_COUNT * ROOMS_PER_STORE * RATE_PLANS_PER_ROOM * INVENTORIES_PER_RATE_PLAN,
                    STORE_COUNT * ROOMS_PER_STORE * RATE_PLANS_PER_ROOM
            );
        }
    }

    private void createPerformanceFixtures() {
        transactionTemplate.executeWithoutResult(status -> {
            for (int storeIndex = 1; storeIndex <= STORE_COUNT; storeIndex++) {
                Store store = storeCommandRepository.save(
                        Store.create(
                                "성능측정 숙소-" + storeIndex,
                                "https://cdn.example.com/perf/store-" + storeIndex + ".jpg",
                                "실DB 성능 측정용 숙소",
                                "서울",
                                "강남구",
                                "서울특별시 강남구 테스트로 " + storeIndex
                        )
                );

                for (int roomIndex = 1; roomIndex <= ROOMS_PER_STORE; roomIndex++) {
                    Room room = roomCommandRepository.save(
                            Room.create(
                                    store,
                                    "객실-" + storeIndex + "-" + roomIndex,
                                    2,
                                    4
                            )
                    );

                    RatePlan stayRatePlan = ratePlanCommandRepository.save(
                            RatePlan.create(room, SaleType.STAY, true)
                    );

                    RatePlan dayUseRatePlan = ratePlanCommandRepository.save(
                            RatePlan.create(room, SaleType.DAY_USE, true)
                    );

                    for (int inventoryIndex = 0; inventoryIndex < INVENTORIES_PER_RATE_PLAN; inventoryIndex++) {
                        LocalDate saleDate = LocalDate.of(2026, 4, 1).plusDays(inventoryIndex);

                        inventoryCommandRepository.save(
                                Inventory.create(
                                        stayRatePlan,
                                        saleDate,
                                        LocalDateTime.of(saleDate, java.time.LocalTime.of(15, 0)),
                                        LocalDateTime.of(saleDate.plusDays(1), java.time.LocalTime.of(11, 0)),
                                        100_000 + roomIndex + inventoryIndex,
                                        10,
                                        true,
                                        null
                                )
                        );

                        inventoryCommandRepository.save(
                                Inventory.create(
                                        dayUseRatePlan,
                                        saleDate,
                                        LocalDateTime.of(saleDate, java.time.LocalTime.of(10, 0)),
                                        LocalDateTime.of(saleDate, java.time.LocalTime.of(14, 0)),
                                        30_000 + roomIndex + inventoryIndex,
                                        10,
                                        true,
                                        4
                                )
                        );
                    }
                }
            }
            entityManager.flush();
            entityManager.clear();
        });
    }
}
