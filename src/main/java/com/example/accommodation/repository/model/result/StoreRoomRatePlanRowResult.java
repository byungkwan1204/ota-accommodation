package com.example.accommodation.repository.model.result;

import com.example.accommodation.domain.SaleType;

public record StoreRoomRatePlanRowResult(
        Long roomId,
        String roomStatus,
        String roomName,
        Integer standardOccupancy,
        Integer maxOccupancy,
        Long ratePlanId,
        SaleType salesType,
        String ratePlanStatus
) {
}
