package com.example.accommodation.repository;

import com.example.accommodation.repository.model.condition.StoreSearchCondition;
import com.example.accommodation.repository.model.result.AdminStoreResult;
import com.example.accommodation.repository.model.result.StoreResult;
import com.example.accommodation.repository.model.result.StoreRoomSummaryResult;
import java.util.List;
import java.util.Optional;

public interface StoreRepository {

    /**
     * <h4> 조건 기반 숙소 조회 </h4>
     * @param condition {@link StoreSearchCondition}
     * @return {@link StoreResult}
     */
    List<StoreResult> findStoresByCondition(StoreSearchCondition condition);

    /**
     * <h4> 숙소 단건 조회 </h4>
     * @param storeId 숙소 ID
     * @return {@link StoreResult}
     */
    Optional<StoreResult> findStoreById(Long storeId);

    /**
     * <h4> 관리자 숙소 목록을 조회한다 </h4>
     * @param condition {@link StoreSearchCondition}
     * @param size 조회 건수
     * @return {@link AdminStoreResult}
     */
    List<AdminStoreResult> findAdminStores(StoreSearchCondition condition);

    /**
     * <h4> 관리자 숙소 단건을 조회한다 </h4>
     * @param storeId 숙소 ID
     * @return {@link AdminStoreResult}
     */
    Optional<AdminStoreResult> findAdminStoreById(Long storeId);

    /**
     * <h4> 숙소의 객실 및 요금제 요약 목록 조회 </h4>
     * @param storeId 숙소 ID
     * @param guestCount 인원 수
     * @return {@link StoreRoomSummaryResult}
     */
    List<StoreRoomSummaryResult> findStoreRooms(Long storeId, Integer guestCount);
}
