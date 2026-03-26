package com.example.accommodation.service.mobile;

import com.example.accommodation.controller.mobile.request.MobileStoreDetailRequest;
import com.example.accommodation.controller.mobile.request.MobileStoreListRequest;
import com.example.accommodation.controller.mobile.request.MobileStoreRoomListRequest;
import com.example.accommodation.controller.mobile.response.MobileStoreDetailResponse;
import com.example.accommodation.controller.mobile.response.MobileStoreListResponse;
import com.example.accommodation.controller.mobile.response.MobileStoreRoomListResponse;
import com.example.accommodation.global.error.NotFoundException;
import com.example.accommodation.repository.InventoryRepository;
import com.example.accommodation.repository.StoreRepository;
import com.example.accommodation.repository.model.condition.StoreSearchCondition;
import com.example.accommodation.repository.model.result.RatePlanInventoryResult;
import com.example.accommodation.repository.model.result.RatePlanPriceResult;
import com.example.accommodation.repository.model.result.StoreResult;
import com.example.accommodation.repository.model.result.StoreRoomRatePlanSummaryResult;
import com.example.accommodation.repository.model.result.StoreRoomSummaryResult;
import com.example.accommodation.service.mobile.policy.MinPricePolicy;
import com.example.accommodation.service.mobile.policy.StoreMinPriceResult;
import com.example.accommodation.service.mobile.policy.StoreRoomPricePolicy;
import com.example.accommodation.service.mobile.policy.StoreRoomPriceResult;
import com.example.accommodation.service.mobile.validator.DateRangeValidator;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MobileStoreService {

    private final DateRangeValidator dateRangeValidator;
    private final StoreRepository storeRepository;
    private final InventoryRepository inventoryRepository;
    private final MinPricePolicy minPricePolicy;
    private final StoreRoomPricePolicy storeRoomPricePolicy;

    /**
     * <h4> 모바일 숙소 검색을 수행한다 </h4>
     * @param request {@link MobileStoreListRequest}
     * @return {@link MobileStoreListResponse}
     */
    public MobileStoreListResponse findStores(MobileStoreListRequest request) {
        // 1단계로 날짜 범위를 검증한다.
        dateRangeValidator.validate(request.checkIn(), request.checkOut());

        // 2단계로 숙소 정보를 조회한다.
        List<StoreResult> storeInfos =
            storeRepository.findStoresByCondition(StoreSearchCondition.fromMobile(request));

        boolean hasNext = storeInfos.size() > request.size();
        List<StoreResult> pagedStoreInfos = hasNext
                ? storeInfos.stream().limit(request.size()).toList()
                : storeInfos;

        // 3단계로 숙소 ID를 추출한다.
        List<Long> storeIds = pagedStoreInfos.stream()
                .map(StoreResult::storeId)
                .toList();

        // 4단계로 요금제 총 판매 금액을 조회한다.
        List<RatePlanPriceResult> ratePlanPrices =
            inventoryRepository.findRatePlanTotalPrice(storeIds, request.checkIn(), request.checkOut());

        // 5단계로 숙소별 최저가를 계산한다.
        Map<Long, StoreMinPriceResult> minPriceByStore = minPricePolicy.calculateMinPriceByStore(ratePlanPrices);

        Long nextCursor =
            hasNext && !pagedStoreInfos.isEmpty() ? pagedStoreInfos.getLast().storeId() : null;

        // 6단계로 응답을 조립한다.
        return MobileStoreListResponse.from(pagedStoreInfos, minPriceByStore, nextCursor, hasNext);
    }

    /**
     * <h4> 모바일 숙소 상세 조회를 수행한다 </h4>
     * @param storeId 숙소 ID
     * @param request {@link MobileStoreDetailRequest}
     * @return {@link MobileStoreDetailResponse}
     */
    public MobileStoreDetailResponse findStoreDetail(Long storeId, MobileStoreDetailRequest request) {
        // 1단계로 날짜 범위를 검증한다.
        dateRangeValidator.validate(request.checkIn(), request.checkOut());

        // 2단계로 숙소 정보를 조회한다.
        StoreResult storeInfo = storeRepository.findStoreById(storeId)
                .orElseThrow(() -> new NotFoundException(
                        "숙소를 찾을 수 없습니다.",
                        new IllegalArgumentException("storeId=" + storeId)
                ));

        // 3단계로 요금제 총 판매 금액을 조회한다.
        List<RatePlanPriceResult> ratePlanPrices =
                inventoryRepository.findRatePlanTotalPrice(List.of(storeId), request.checkIn(), request.checkOut());

        // 4단계로 숙소별 최저가를 계산한다.
        Map<Long, StoreMinPriceResult> minPriceByStore = minPricePolicy.calculateMinPriceByStore(ratePlanPrices);

        // 5단계로 응답을 조립한다.
        return MobileStoreDetailResponse.from(storeInfo, minPriceByStore.get(storeId));
    }

    /**
     * <h4> 모바일 숙소 객실 목록 조회를 수행한다 </h4>
     * @param storeId 숙소 ID
     * @param request {@link MobileStoreRoomListRequest}
     * @return {@link MobileStoreRoomListResponse}
     */
    public MobileStoreRoomListResponse findStoreRooms(Long storeId, MobileStoreRoomListRequest request) {
        // 1단계로 날짜 범위를 검증한다.
        dateRangeValidator.validate(request.checkIn(), request.checkOut());

        // 2단계로 숙소 정보를 조회한다.
        storeRepository.findStoreById(storeId)
                .orElseThrow(() -> new NotFoundException(
                        "숙소를 찾을 수 없습니다.",
                        new IllegalArgumentException("storeId=" + storeId)
                ));

        // 3단계로 객실 및 요금제 요약 정보를 조회한다.
        List<StoreRoomSummaryResult> roomSummaries =
                storeRepository.findStoreRooms(storeId, request.guestCount());

        List<Long> ratePlanIds = roomSummaries.stream()
                .flatMap(room -> room.ratePlans().stream())
                .map(StoreRoomRatePlanSummaryResult::ratePlanId)
                .toList();

        // 4단계로 요금제 인벤토리 목록을 조회한다.
        List<RatePlanInventoryResult> inventories =
                inventoryRepository.findRatePlanInventories(ratePlanIds, request.checkIn(), request.checkOut());

        // 5단계로 객실별 숙박/대실 최저가를 계산한다.
        Map<Long, StoreRoomPriceResult> roomPriceMap =
                storeRoomPricePolicy.calculateRoomPrices(roomSummaries, inventories, request.checkIn(), request.checkOut());

        // 6단계로 응답을 조립한다.
        return MobileStoreRoomListResponse.from(roomSummaries, roomPriceMap);
    }
}
