package com.example.accommodation.repository.model.result;

import java.time.LocalDate;

public record StorePriceInventoryResult(
        Long ratePlanId,
        LocalDate saleDate,
        Integer sellPrice
) {
}
