package com.example.accommodation.controller.partner.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.example.accommodation.domain.Inventory;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import lombok.Builder;

@Schema(description = "파트너 날짜별 재고 등록 응답")
@Builder
public record PartnerInventoryCreateResponse(
        @Schema(description = "인벤토리 ID", example = "3001")
        Long inventoryId,
        @Schema(description = "요금제 ID", example = "2001")
        Long ratePlanId,
        @Schema(description = "판매 일자", example = "2026-03-23")
        @JsonFormat(pattern = "yyyy-MM-dd")
        LocalDate saleDate,
        @Schema(description = "메시지", example = "재고가 등록되었습니다.")
        String message
) {
    public static PartnerInventoryCreateResponse from(Inventory inventory) {
        return PartnerInventoryCreateResponse.builder()
                .inventoryId(inventory.getId())
                .ratePlanId(inventory.getRatePlan().getId())
                .saleDate(inventory.getSaleDate())
                .message("재고가 등록되었습니다.")
                .build();
    }
}
