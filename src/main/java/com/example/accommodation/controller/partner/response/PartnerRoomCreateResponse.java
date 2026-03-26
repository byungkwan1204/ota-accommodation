package com.example.accommodation.controller.partner.response;

import com.example.accommodation.domain.Room;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Schema(description = "파트너 객실 등록 응답")
@Builder
public record PartnerRoomCreateResponse(
        @Schema(description = "객실 ID", example = "1001")
        Long roomId,
        @Schema(description = "숙소 ID", example = "101")
        Long storeId,
        @Schema(description = "메시지", example = "객실이 등록되었습니다.")
        String message
) {
    public static PartnerRoomCreateResponse from(Room room) {
        return PartnerRoomCreateResponse.builder()
                .roomId(room.getId())
                .storeId(room.getStore().getId())
                .message("객실이 등록되었습니다.")
                .build();
    }
}
