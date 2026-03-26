package com.example.accommodation.controller.mobile.response;

import com.example.accommodation.service.mobile.policy.StoreRoomPriceResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record RoomDayUseInfo(
        @Schema(description = "대실 요금제 ID", example = "2001")
        Long ratePlanId,
        @Schema(description = "대실 이용 시간", example = "4")
        Integer useTime,
        @Schema(description = "대실 판매 금액", example = "39000")
        Integer price
) {
    public static RoomDayUseInfo from(StoreRoomPriceResult roomPriceResult) {
        if (roomPriceResult == null || roomPriceResult.dayUse() == null) {
            return null;
        }

        return RoomDayUseInfo.builder()
                .ratePlanId(roomPriceResult.dayUse().ratePlanId())
                .useTime(roomPriceResult.dayUse().useTime())
                .price(roomPriceResult.dayUse().price())
                .build();
    }
}
