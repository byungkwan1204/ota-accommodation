package com.example.accommodation.external.dto;

import com.example.accommodation.domain.SaleType;
import java.util.List;

public record ExternalRatePlanSyncData(
        SaleType saleType,
        boolean isSellable,
        List<ExternalInventorySyncData> inventories
) {
}
