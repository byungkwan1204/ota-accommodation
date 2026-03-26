package com.example.accommodation.repository.model.condition;

import java.time.LocalDate;
import lombok.Builder;

@Builder
public record StoreRoomSearchCondition(
        Long storeId,
        LocalDate checkIn,
        LocalDate checkOut,
        LocalDate lastSaleDate,
        Integer guestCount
) {
    public static StoreRoomSearchCondition of(
            Long storeId,
            LocalDate checkIn,
            LocalDate checkOut,
            Integer guestCount
    ) {
        return StoreRoomSearchCondition.builder()
            .storeId(storeId)
            .checkIn(checkIn)
            .checkOut(checkOut)
            .lastSaleDate(checkOut.isAfter(checkIn) ? checkOut.minusDays(1) : checkOut)
            .guestCount(guestCount)
            .build();
    }
}
