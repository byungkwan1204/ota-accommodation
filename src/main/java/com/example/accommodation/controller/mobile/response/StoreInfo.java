package com.example.accommodation.controller.mobile.response;

import com.example.accommodation.repository.model.result.StoreResult;
import com.example.accommodation.service.mobile.policy.StoreMinPriceResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Builder
public record StoreInfo(

        @Schema(description = "숙소 ID", example = "101")
        Long storeId,
        @Schema(description = "숙소명", example = "시티 스테이")
        String name,
        @Schema(description = "썸네일 이미지", example = "https://cdn.example.com/store/101.jpg")
        String thumbnail,
        @Schema(description = "숙박 최저가", example = "89000")
        Integer minStayPrice,
        @Schema(description = "대실 최저가", example = "35000")
        Integer minDayUsePrice
) {
    public static StoreInfo from(StoreResult storeInfo, StoreMinPriceResult minPriceResult) {
        return StoreInfo.builder()
                .storeId(storeInfo.storeId())
                .name(storeInfo.name())
                .thumbnail(storeInfo.thumbnail())
                .minStayPrice(minPriceResult != null ? minPriceResult.minStayPrice() : null)
                .minDayUsePrice(minPriceResult != null ? minPriceResult.minDayUsePrice() : null)
                .build();
    }
}
