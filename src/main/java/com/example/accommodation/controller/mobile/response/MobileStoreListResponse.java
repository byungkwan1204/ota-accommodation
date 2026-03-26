package com.example.accommodation.controller.mobile.response;

import com.example.accommodation.repository.model.result.StoreResult;
import com.example.accommodation.service.mobile.policy.StoreMinPriceResult;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;
import lombok.Builder;

@Schema(description = "모바일 숙소 목록 조회 응답")
@Builder
public record MobileStoreListResponse(

        @ArraySchema(schema = @Schema(implementation = StoreInfo.class))
        List<StoreInfo> stores,
        @Schema(description = "다음 조회를 위한 커서", example = "101", nullable = true)
        Long nextCursor,
        @Schema(description = "다음 페이지 존재 여부", example = "true")
        boolean hasNext
) {
    public static MobileStoreListResponse from(
            List<StoreResult> storeInfos,
            Map<Long, StoreMinPriceResult> minPriceByStore,
            Long nextCursor,
            boolean hasNext
    ) {
        return MobileStoreListResponse.builder()
                .stores(storeInfos.stream()
                        .map(storeInfo -> StoreInfo.from(storeInfo, minPriceByStore.get(storeInfo.storeId())))
                        .toList())
                .nextCursor(nextCursor)
                .hasNext(hasNext)
                .build();
    }
}
