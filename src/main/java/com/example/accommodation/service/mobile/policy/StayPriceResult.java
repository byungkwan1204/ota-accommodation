package com.example.accommodation.service.mobile.policy;

import java.time.LocalDateTime;
import lombok.Builder;

@Builder
public record StayPriceResult(
        Long ratePlanId,
        LocalDateTime checkIn,
        LocalDateTime checkOut,
        Integer price
) {
}
