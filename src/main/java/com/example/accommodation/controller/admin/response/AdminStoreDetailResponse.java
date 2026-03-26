package com.example.accommodation.controller.admin.response;

import com.example.accommodation.domain.StoreStatus;
import com.example.accommodation.domain.StoreType;
import com.example.accommodation.repository.model.result.AdminStoreResult;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Builder;

@Schema(description = "관리자 숙소 상세 조회 응답")
@Builder
public record AdminStoreDetailResponse(
        @Schema(description = "숙소 ID", example = "1")
        Long storeId,
        @Schema(description = "외부 숙소 ID", example = "EXT-STORE-1001")
        String externalId,
        @Schema(description = "숙소 유형", implementation = StoreType.class)
        StoreType storeType,
        @Schema(description = "숙소명", example = "도심 호텔")
        String name,
        @Schema(description = "썸네일 URL")
        String thumbnail,
        @Schema(description = "설명")
        String description,
        @Schema(description = "상위 지역")
        String topRegionName,
        @Schema(description = "하위 지역")
        String subRegionName,
        @Schema(description = "주소")
        String address,
        @Schema(description = "상태", implementation = StoreStatus.class)
        StoreStatus status,
        @Schema(description = "생성일시")
        LocalDateTime createdAt,
        @Schema(description = "수정일시")
        LocalDateTime updatedAt
) {
    public static AdminStoreDetailResponse from(AdminStoreResult store) {
        return AdminStoreDetailResponse.builder()
                .storeId(store.storeId())
                .externalId(store.externalId())
                .storeType(store.storeType())
                .name(store.name())
                .thumbnail(store.thumbnail())
                .description(store.description())
                .topRegionName(store.topRegionName())
                .subRegionName(store.subRegionName())
                .address(store.address())
                .status(store.status())
                .createdAt(store.createdAt())
                .updatedAt(store.updatedAt())
                .build();
    }
}
