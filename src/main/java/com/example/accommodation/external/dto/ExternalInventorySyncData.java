package com.example.accommodation.external.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ExternalInventorySyncData(
        LocalDate saleDate,
        LocalDateTime checkIn,
        LocalDateTime checkOut,
        Integer sellPrice,
        Integer totalCount,
        boolean isSellable,
        Integer useTime
) {
}
