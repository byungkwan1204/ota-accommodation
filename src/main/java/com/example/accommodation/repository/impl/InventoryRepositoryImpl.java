package com.example.accommodation.repository.impl;

import static com.example.accommodation.domain.QInventory.inventory;
import static com.example.accommodation.domain.QRatePlan.ratePlan;
import static com.example.accommodation.domain.QRoom.room;
import static com.example.accommodation.domain.QStore.store;

import com.example.accommodation.domain.InventoryStatus;
import com.example.accommodation.domain.RatePlanStatus;
import com.example.accommodation.domain.RoomStatus;
import com.example.accommodation.domain.SaleType;
import com.example.accommodation.repository.InventoryRepository;
import com.example.accommodation.repository.model.result.RatePlanInventoryResult;
import com.example.accommodation.repository.model.result.RatePlanPriceResult;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class InventoryRepositoryImpl implements InventoryRepository {

    private final JPAQueryFactory jpaQueryFactory;

    /**
     * <h4> 요금제별 총 판매 금액 조회 </h4>
     * @param storeIds 숙소 ID 목록
     * @param checkIn 체크인 일자
     * @param checkOut 체크아웃 일자
     * @return {@link RatePlanPriceResult}
     */
    @Override
    public List<RatePlanPriceResult> findRatePlanTotalPrice(
            List<Long> storeIds,
            LocalDate checkIn,
            LocalDate checkOut
    ) {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);

        if (storeIds.isEmpty()) {
            return List.of();
        }

        return jpaQueryFactory
                .select(
                        Projections.constructor(
                                RatePlanPriceResult.class,
                                ratePlan.id,
                                store.id,
                                ratePlan.saleType,
                                inventory.sellPrice.sum()
                        )
                )
                .from(inventory)
                .join(ratePlan).on(inventory.ratePlan.eq(ratePlan))
                .join(room).on(ratePlan.room.eq(room))
                .join(store).on(room.store.eq(store))
                .where(
                        store.id.in(storeIds),
                        room.status.eq(RoomStatus.STABLE),
                        ratePlan.status.eq(RatePlanStatus.STABLE),
                        ratePlan.isSellable.isTrue(),
                        inventory.status.eq(InventoryStatus.STABLE),
                        inventory.isSellable.isTrue(),
                        inventory.remainCount.gt(0),
                        saleDateCondition(checkIn, checkOut)
                )
                .groupBy(ratePlan.id, store.id, ratePlan.saleType)
                .having(
                        ratePlan.saleType.eq(SaleType.STAY)
                                .and(inventory.saleDate.count().eq(nights))
                                .or(ratePlan.saleType.eq(SaleType.DAY_USE)
                                        .and(inventory.saleDate.count().eq(1L)))
                )
                .fetch();
    }

    @Override
    public Optional<Integer> findRatePlanTotalPrice(Long ratePlanId, LocalDate checkIn, LocalDate checkOut) {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);

        return Optional.ofNullable(
                jpaQueryFactory
                        .select(inventory.sellPrice.sum())
                        .from(inventory)
                        .join(ratePlan).on(inventory.ratePlan.eq(ratePlan))
                        .join(room).on(ratePlan.room.eq(room))
                        .where(
                                ratePlan.id.eq(ratePlanId),
                                room.status.eq(RoomStatus.STABLE),
                                ratePlan.status.eq(RatePlanStatus.STABLE),
                                ratePlan.isSellable.isTrue(),
                                inventory.status.eq(InventoryStatus.STABLE),
                                inventory.isSellable.isTrue(),
                                inventory.remainCount.gt(0),
                                saleDateCondition(checkIn, checkOut)
                        )
                        .groupBy(ratePlan.id, ratePlan.saleType)
                        .having(
                                ratePlan.saleType.eq(SaleType.STAY)
                                        .and(inventory.saleDate.count().eq(nights))
                                        .or(ratePlan.saleType.eq(SaleType.DAY_USE)
                                                .and(inventory.saleDate.count().eq(1L)))
                        )
                        .fetchOne()
        );
    }

    @Override
    public List<RatePlanInventoryResult> findRatePlanInventories(
            List<Long> ratePlanIds,
            LocalDate checkIn,
            LocalDate checkOut
    ) {
        if (ratePlanIds.isEmpty()) {
            return List.of();
        }

        return jpaQueryFactory
                .select(
                        Projections.constructor(
                                RatePlanInventoryResult.class,
                                ratePlan.id,
                                ratePlan.saleType,
                                inventory.saleDate,
                                inventory.checkIn,
                                inventory.checkOut,
                                inventory.useTime,
                                inventory.sellPrice
                        )
                )
                .from(inventory)
                .join(ratePlan).on(inventory.ratePlan.eq(ratePlan))
                .join(room).on(ratePlan.room.eq(room))
                .where(
                        ratePlan.id.in(ratePlanIds),
                        room.status.eq(RoomStatus.STABLE),
                        ratePlan.status.eq(RatePlanStatus.STABLE),
                        ratePlan.isSellable.isTrue(),
                        inventory.status.eq(InventoryStatus.STABLE),
                        inventory.isSellable.isTrue(),
                        inventory.remainCount.gt(0),
                        inventory.saleDate.goe(checkIn),
                        inventory.saleDate.lt(checkOut)
                )
                .orderBy(ratePlan.id.asc(), inventory.saleDate.asc())
                .fetch();
    }

    private BooleanExpression saleDateCondition(LocalDate checkIn, LocalDate checkOut) {
        return ratePlan.saleType.eq(SaleType.STAY)
                .and(inventory.saleDate.goe(checkIn))
                .and(inventory.saleDate.lt(checkOut))
                .or(ratePlan.saleType.eq(SaleType.DAY_USE)
                        .and(inventory.saleDate.eq(checkIn)));
    }
}
