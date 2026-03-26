package com.example.accommodation.repository.model.result;

import com.example.accommodation.domain.StoreStatus;
import com.example.accommodation.domain.StoreType;
import java.time.LocalDateTime;

public record AdminStoreResult(
        Long storeId,
        String externalId,
        StoreType storeType,
        String name,
        String thumbnail,
        String description,
        String topRegionName,
        String subRegionName,
        String address,
        StoreStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
