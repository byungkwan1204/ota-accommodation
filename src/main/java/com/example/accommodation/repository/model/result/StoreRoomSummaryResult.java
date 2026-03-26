package com.example.accommodation.repository.model.result;

import java.util.List;

public record StoreRoomSummaryResult(
        Long roomId,
        String status,
        String name,
        Integer standardOccupancy,
        Integer maxOccupancy,
        List<StoreRoomRatePlanSummaryResult> ratePlans
) {
}
