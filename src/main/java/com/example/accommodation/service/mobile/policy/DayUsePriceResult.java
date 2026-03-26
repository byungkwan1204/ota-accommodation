package com.example.accommodation.service.mobile.policy;

import lombok.Builder;

@Builder
public record DayUsePriceResult(
        Long ratePlanId,
        Integer useTime,
        Integer price
) {
}
