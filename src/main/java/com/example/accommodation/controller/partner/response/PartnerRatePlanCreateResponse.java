package com.example.accommodation.controller.partner.response;

import com.example.accommodation.domain.RatePlan;
import com.example.accommodation.domain.SaleType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Schema(description = "파트너 요금 정책 등록 응답")
@Builder
public record PartnerRatePlanCreateResponse(
        @Schema(description = "요금제 ID", example = "2001")
        Long ratePlanId,
        @Schema(description = "객실 ID", example = "1001")
        Long roomId,
        @Schema(description = "판매 유형", implementation = SaleType.class)
        SaleType saleType,
        @Schema(description = "메시지", example = "요금 정책이 등록되었습니다.")
        String message
) {
    public static PartnerRatePlanCreateResponse from(RatePlan ratePlan) {
        return PartnerRatePlanCreateResponse.builder()
                .ratePlanId(ratePlan.getId())
                .roomId(ratePlan.getRoom().getId())
                .saleType(ratePlan.getSaleType())
                .message("요금 정책이 등록되었습니다.")
                .build();
    }
}
