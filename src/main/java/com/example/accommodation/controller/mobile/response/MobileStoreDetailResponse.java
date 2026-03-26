package com.example.accommodation.controller.mobile.response;

import com.example.accommodation.repository.model.result.StoreResult;
import com.example.accommodation.service.mobile.policy.StoreMinPriceResult;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Schema(description = "모바일 숙소 상세 조회 응답")
@Builder
public record MobileStoreDetailResponse(
        @Schema(description = "숙소 ID", example = "101")
        Long storeId,
        @Schema(description = "숙소명", example = "시티 스테이")
        String name,
        @Schema(description = "대표 이미지", example = "https://cdn.example.com/store/101.jpg")
        String image,
        @Schema(description = "숙소 설명", example = "도심형 비즈니스 숙소")
        String description,
        @Schema(description = "상위 지역명", example = "서울")
        String topRegionName,
        @Schema(description = "하위 지역명", example = "강남구")
        String subRegionName,
        @Schema(description = "주소", example = "서울특별시 강남구 테헤란로 100")
        String address,
        @Schema(description = "숙박 최저가", example = "89000")
        Integer minStayPrice,
        @Schema(description = "대실 최저가", example = "35000")
        Integer minDayUsePrice
) {
    public static MobileStoreDetailResponse from(StoreResult storeInfo, StoreMinPriceResult minPriceResult) {
        return MobileStoreDetailResponse.builder()
                .storeId(storeInfo.storeId())
                .name(storeInfo.name())
                .image(storeInfo.thumbnail())
                .description(storeInfo.description())
                .topRegionName(storeInfo.topRegionName())
                .subRegionName(storeInfo.subRegionName())
                .address(storeInfo.address())
                .minStayPrice(minPriceResult != null ? minPriceResult.minStayPrice() : null)
                .minDayUsePrice(minPriceResult != null ? minPriceResult.minDayUsePrice() : null)
                .build();
    }
}
