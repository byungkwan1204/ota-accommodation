package com.example.accommodation.service.mobile.policy;

import lombok.Builder;

@Builder
public record StoreMinPriceResult(
        Integer minStayPrice,
        Integer minDayUsePrice
) {
}
