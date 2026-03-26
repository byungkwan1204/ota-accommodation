package com.example.accommodation.service.mobile.policy;

import java.time.LocalDateTime;
import lombok.Builder;

@Builder
public record StoreRoomPriceResult(
        DayUsePriceResult dayUse,
        StayPriceResult stay
) {
}
