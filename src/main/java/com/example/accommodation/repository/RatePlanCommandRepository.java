package com.example.accommodation.repository;

import com.example.accommodation.domain.RatePlan;
import com.example.accommodation.domain.SaleType;
import java.util.Optional;

public interface RatePlanCommandRepository {

    /**
     * <h4> 요금제를 저장한다 </h4>
     * @param ratePlan 요금제
     * @return {@link RatePlan}
     */
    RatePlan save(RatePlan ratePlan);

    /**
     * <h4> 객실과 판매 유형으로 요금제를 조회한다 </h4>
     * @param roomId 객실 ID
     * @param saleType 판매 유형
     * @return {@link RatePlan}
     */
    Optional<RatePlan> findByRoomIdAndSaleType(Long roomId, SaleType saleType);

    /**
     * <h4> 정상 상태 요금제를 조회한다 </h4>
     * @param ratePlanId 요금제 ID
     * @return {@link RatePlan}
     */
    Optional<RatePlan> findStableById(Long ratePlanId);
}
