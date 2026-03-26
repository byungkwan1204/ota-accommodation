package com.example.accommodation.repository;

import com.example.accommodation.domain.Store;
import java.util.Optional;

public interface StoreCommandRepository {

    /**
     * <h4> 숙소를 저장한다 </h4>
     * @param store 숙소
     * @return {@link Store}
     */
    Store save(Store store);

    /**
     * <h4> 외부 연동 ID로 숙소를 조회한다 </h4>
     * @param externalId 외부 숙소 ID
     * @return {@link Store}
     */
    Optional<Store> findByExternalId(String externalId);

    /**
     * <h4> 정상 상태 숙소를 조회한다 </h4>
     * @param storeId 숙소 ID
     * @return {@link Store}
     */
    Optional<Store> findStableById(Long storeId);
}
