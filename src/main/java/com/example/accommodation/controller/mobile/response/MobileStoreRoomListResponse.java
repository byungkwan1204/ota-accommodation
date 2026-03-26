package com.example.accommodation.controller.mobile.response;

import com.example.accommodation.repository.model.result.StoreRoomSummaryResult;
import com.example.accommodation.service.mobile.policy.StoreRoomPriceResult;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;
import lombok.Builder;

@Schema(description = "모바일 숙소 객실 목록 조회 응답")
@Builder
public record MobileStoreRoomListResponse(

        @ArraySchema(schema = @Schema(implementation = RoomInfo.class))
        List<RoomInfo> rooms
) {
    public static MobileStoreRoomListResponse from(
            List<StoreRoomSummaryResult> rooms,
            Map<Long, StoreRoomPriceResult> roomPriceMap
    ) {
        return MobileStoreRoomListResponse.builder()
                .rooms(rooms.stream()
                        .map(room -> RoomInfo.from(room, roomPriceMap.get(room.roomId())))
                        .toList())
                .build();
    }
}
