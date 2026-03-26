package com.example.accommodation.repository;

import com.example.accommodation.domain.Inventory;
import java.time.LocalDate;
import java.util.List;

public interface InventoryCommandRepository {

    /**
     * <h4> 인벤토리를 저장한다 </h4>
     * @param inventory 인벤토리
     * @return {@link Inventory}
     */
    Inventory save(Inventory inventory);

    /**
     * <h4> 요금제와 판매일자로 인벤토리를 조회한다 </h4>
     * @param ratePlanId 요금제 ID
     * @param saleDate 판매 일자
     * @return {@link Inventory}
     */
    java.util.Optional<Inventory> findByRatePlanIdAndSaleDate(Long ratePlanId, LocalDate saleDate);

    /**
     * <h4> 요금제와 판매일자 기준 인벤토리 존재 여부를 조회한다 </h4>
     * @param ratePlanId 요금제 ID
     * @param saleDate 판매 일자
     * @return 존재 여부
     */
    boolean existsByRatePlanIdAndSaleDate(Long ratePlanId, LocalDate saleDate);

    /**
     * <h4> 판매 가능한 인벤토리 목록을 조회한다 </h4>
     * @param ratePlanId 요금제 ID
     * @param checkIn 체크인 일자
     * @param checkOut 체크아웃 일자
     * @return {@link Inventory}
     */
    List<Inventory> findSellableInventories(Long ratePlanId, LocalDate checkIn, LocalDate checkOut);

    /**
     * <h4> 인벤토리 재고를 일괄 차감한다 </h4>
     * @param ratePlanId 요금제 ID
     * @param checkIn 체크인 일자
     * @param checkOut 체크아웃 일자
     * @return 처리 건수
     */
    long decreaseRemainCount(Long ratePlanId, LocalDate checkIn, LocalDate checkOut);

    /**
     * <h4> 인벤토리 재고를 일괄 복구한다 </h4>
     * @param ratePlanId 요금제 ID
     * @param checkIn 체크인 일자
     * @param checkOut 체크아웃 일자
     * @return 처리 건수
     */
    long restoreRemainCount(Long ratePlanId, LocalDate checkIn, LocalDate checkOut);
}
