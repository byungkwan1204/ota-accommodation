package com.example.accommodation.controller.admin.response;

import com.example.accommodation.repository.model.result.AdminStoreResult;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Builder;

@Schema(description = "관리자 숙소 목록 조회 응답")
@Builder
public record AdminStoreListResponse(
        @ArraySchema(schema = @Schema(implementation = AdminStoreInfo.class))
        List<AdminStoreInfo> stores,
        @Schema(description = "현재 페이지", example = "1")
        int page,
        @Schema(description = "조회 건수", example = "20")
        int size,
        @Schema(description = "다음 페이지 존재 여부", example = "true")
        boolean hasNext
) {
    public static AdminStoreListResponse from(List<AdminStoreResult> stores, int page, int size, boolean hasNext) {
        return AdminStoreListResponse.builder()
                .stores(stores.stream().map(AdminStoreInfo::from).toList())
                .page(page)
                .size(size)
                .hasNext(hasNext)
                .build();
    }
}
