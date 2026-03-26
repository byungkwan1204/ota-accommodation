package com.example.accommodation.controller.partner.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "파트너 날짜별 재고 등록 요청")
public record PartnerInventoryCreateRequest(

        @Schema(description = "요금제 ID", example = "2001")
        @NotNull(message = "요금제 ID는 필수 입력 값 입니다.")
        @Positive(message = "요금제 ID는 1 이상이어야 합니다.")
        Long ratePlanId,

        @Schema(description = "판매 일자", example = "2026-03-23")
        @NotNull(message = "판매 일자는 필수 입력 값 입니다.")
        LocalDate saleDate,

        @Schema(description = "입실 일시", example = "2026-03-23T15:00:00")
        @NotNull(message = "입실 일시는 필수 입력 값 입니다.")
        LocalDateTime checkIn,

        @Schema(description = "퇴실 일시", example = "2026-03-24T11:00:00")
        @NotNull(message = "퇴실 일시는 필수 입력 값 입니다.")
        LocalDateTime checkOut,

        @Schema(description = "판매 금액", example = "99000")
        @NotNull(message = "판매 금액은 필수 입력 값 입니다.")
        @Positive(message = "판매 금액은 1 이상이어야 합니다.")
        Integer sellPrice,

        @Schema(description = "총 수량", example = "5")
        @NotNull(message = "총 수량은 필수 입력 값 입니다.")
        @Positive(message = "총 수량은 1 이상이어야 합니다.")
        Integer totalCount,

        @Schema(description = "판매 가능 여부", example = "true")
        @NotNull(message = "판매 가능 여부는 필수 입력 값 입니다.")
        Boolean isSellable,

        @Schema(description = "대실 이용 시간", example = "4", nullable = true)
        Integer useTime
) {
}
