package com.example.accommodation.external.dto;

import java.util.List;

public record ExternalRoomSyncData(
        String name,
        Integer standardOccupancy,
        Integer maxOccupancy,
        List<ExternalRatePlanSyncData> ratePlans
) {
}
