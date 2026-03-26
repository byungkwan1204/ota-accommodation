package com.example.accommodation.controller.mobile.response;

import com.example.accommodation.service.mobile.policy.StoreRoomPriceResult;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Builder;

@Builder
public record RoomStayInfo(
        @Schema(description = "숙박 요금제 ID", example = "2002")
        Long ratePlanId,
        @Schema(description = "입실 시간", example = "2026-03-23T15:00:00")
        LocalDateTime checkIn,
        @Schema(description = "퇴실 시간", example = "2026-03-24T11:00:00")
        LocalDateTime checkOut,
        @Schema(description = "숙박 판매 금액", example = "99000")
        Integer price
) {
    public static RoomStayInfo from(StoreRoomPriceResult roomPriceResult) {
        if (roomPriceResult == null || roomPriceResult.stay() == null) {
            return null;
        }

        return RoomStayInfo.builder()
                .ratePlanId(roomPriceResult.stay().ratePlanId())
                .checkIn(roomPriceResult.stay().checkIn())
                .checkOut(roomPriceResult.stay().checkOut())
                .price(roomPriceResult.stay().price())
                .build();
    }
}
