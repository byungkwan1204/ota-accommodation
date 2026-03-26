package com.example.accommodation.repository.model.result;

import java.time.LocalDate;

public record StoreInventoryResult(
        LocalDate saleDate,
        Integer sellPrice,
        Integer totalCount,
        Integer soldCount,
        Integer remainCount,
        String status,
        boolean isSellable,
        Integer useTime
) {
}
