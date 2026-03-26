package com.example.accommodation.repository.model.result;

import com.example.accommodation.domain.SaleType;

public record StorePriceRatePlanResult(
        Long storeId,
        Long ratePlanId,
        SaleType saleType
) {
}
