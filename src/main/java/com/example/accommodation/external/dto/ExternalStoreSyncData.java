package com.example.accommodation.external.dto;

import java.util.List;

public record ExternalStoreSyncData(
        String externalId,
        String name,
        String thumbnail,
        String description,
        String topRegionName,
        String subRegionName,
        String address,
        List<ExternalRoomSyncData> rooms
) {
}
