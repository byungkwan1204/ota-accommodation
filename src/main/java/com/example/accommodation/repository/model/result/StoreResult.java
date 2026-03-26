package com.example.accommodation.repository.model.result;

public record StoreResult(
        Long storeId,
        String name,
        String thumbnail,
        String description,
        String topRegionName,
        String subRegionName,
        String address,
        Integer minStayPrice,
        Integer minDayUsePrice
) {
}
