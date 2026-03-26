package com.example.accommodation.repository.model.result;

import com.example.accommodation.domain.SaleType;
import lombok.Builder;
import lombok.Getter;

@Getter
public class RatePlanPriceResult {

    private final Long ratePlanId;
    private final Long storeId;
    private final SaleType saleType;
    private final Integer totalPrice;

    @Builder
    public RatePlanPriceResult(
            Long ratePlanId,
            Long storeId,
            SaleType saleType,
            Integer totalPrice
    ) {
        this.ratePlanId = ratePlanId;
        this.storeId = storeId;
        this.saleType = saleType;
        this.totalPrice = totalPrice;
    }
}
