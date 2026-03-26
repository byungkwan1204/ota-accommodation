package com.example.accommodation.repository;

import com.example.accommodation.repository.model.result.RatePlanInventoryResult;
import com.example.accommodation.repository.model.result.RatePlanPriceResult;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface InventoryRepository {

    /**
     * <h4> 요금제별 총 판매 금액 조회 </h4>
     * @param storeIds 숙소 ID 목록
     * @param checkIn 체크인 일자
     * @param checkOut 체크아웃 일자
     * @return {@link RatePlanPriceResult}
     */
    List<RatePlanPriceResult> findRatePlanTotalPrice(List<Long> storeIds, LocalDate checkIn, LocalDate checkOut);

    /**
     * <h4> 단일 요금제 총 판매 금액 조회 </h4>
     * @param ratePlanId 요금제 ID
     * @param checkIn 체크인 일자
     * @param checkOut 체크아웃 일자
     * @return 총 판매 금액
     */
    Optional<Integer> findRatePlanTotalPrice(Long ratePlanId, LocalDate checkIn, LocalDate checkOut);

    /**
     * <h4> 요금제별 인벤토리 목록 조회 </h4>
     * @param ratePlanIds 요금제 ID 목록
     * @param checkIn 체크인 일자
     * @param checkOut 체크아웃 일자
     * @return {@link RatePlanInventoryResult}
     */
    List<RatePlanInventoryResult> findRatePlanInventories(List<Long> ratePlanIds, LocalDate checkIn, LocalDate checkOut);
}
