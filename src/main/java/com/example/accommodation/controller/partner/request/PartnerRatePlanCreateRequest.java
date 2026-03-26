package com.example.accommodation.controller.partner.request;

import com.example.accommodation.domain.SaleType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "파트너 요금 정책 등록 요청")
public record PartnerRatePlanCreateRequest(

        @Schema(description = "객실 ID", example = "1001")
        @NotNull(message = "객실 ID는 필수 입력 값 입니다.")
        @Positive(message = "객실 ID는 1 이상이어야 합니다.")
        Long roomId,

        @Schema(description = "판매 유형", implementation = SaleType.class)
        @NotNull(message = "판매 유형은 필수 입력 값 입니다.")
        SaleType saleType,

        @Schema(description = "판매 가능 여부", example = "true")
        @NotNull(message = "판매 가능 여부는 필수 입력 값 입니다.")
        Boolean isSellable
) {
}
