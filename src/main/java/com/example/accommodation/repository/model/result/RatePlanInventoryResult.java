package com.example.accommodation.repository.model.result;

import com.example.accommodation.domain.SaleType;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record RatePlanInventoryResult(
        Long ratePlanId,
        SaleType saleType,
        LocalDate saleDate,
        LocalDateTime checkIn,
        LocalDateTime checkOut,
        Integer useTime,
        Integer sellPrice
) {
}
