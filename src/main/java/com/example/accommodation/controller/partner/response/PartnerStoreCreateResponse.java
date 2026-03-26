package com.example.accommodation.controller.partner.response;

import com.example.accommodation.domain.Store;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Schema(description = "파트너 숙소 등록 응답")
@Builder
public record PartnerStoreCreateResponse(
        @Schema(description = "숙소 ID", example = "101")
        Long storeId,
        @Schema(description = "메시지", example = "숙소가 등록되었습니다.")
        String message
) {
    public static PartnerStoreCreateResponse from(Store store) {
        return PartnerStoreCreateResponse.builder()
                .storeId(store.getId())
                .message("숙소가 등록되었습니다.")
                .build();
    }
}
