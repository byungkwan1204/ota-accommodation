package com.example.accommodation.controller.mobile.response;

import com.example.accommodation.repository.model.result.StoreRoomSummaryResult;
import com.example.accommodation.service.mobile.policy.StoreRoomPriceResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record RoomInfo(
        @Schema(description = "객실 ID", example = "1001")
        Long roomId,
        @Schema(description = "객실명", example = "스탠다드 더블")
        String name,
        @Schema(description = "기준 인원", example = "2")
        Integer standardOccupancy,
        @Schema(description = "최대 수용 인원", example = "4")
        Integer maxOccupancy,
        @Schema(description = "대실 정보")
        RoomDayUseInfo dayUse,
        @Schema(description = "숙박 정보")
        RoomStayInfo stay
) {
    public static RoomInfo from(StoreRoomSummaryResult room, StoreRoomPriceResult roomPriceResult) {
        return RoomInfo.builder()
                .roomId(room.roomId())
                .name(room.name())
                .standardOccupancy(room.standardOccupancy())
                .maxOccupancy(room.maxOccupancy())
                .dayUse(RoomDayUseInfo.from(roomPriceResult))
                .stay(RoomStayInfo.from(roomPriceResult))
                .build();
    }
}
