package com.example.accommodation.controller.external.request;

import com.example.accommodation.external.dto.ExternalInventorySyncData;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "외부 인벤토리 웹훅 요청")
public record ExternalInventoryWebhookRequest(
        @Schema(description = "판매일", example = "2026-03-25")
        @NotNull(message = "판매일은 필수 입력 값 입니다.")
        LocalDate saleDate,

        @Schema(description = "입실 일시", example = "2026-03-25T15:00:00")
        @NotNull(message = "입실 일시는 필수 입력 값 입니다.")
        LocalDateTime checkIn,

        @Schema(description = "퇴실 일시", example = "2026-03-26T11:00:00")
        @NotNull(message = "퇴실 일시는 필수 입력 값 입니다.")
        LocalDateTime checkOut,

        @Schema(description = "판매 금액", example = "120000")
        @NotNull(message = "판매 금액은 필수 입력 값 입니다.")
        @Positive(message = "판매 금액은 1 이상이어야 합니다.")
        Integer sellPrice,

        @Schema(description = "총 수량", example = "3")
        @NotNull(message = "총 수량은 필수 입력 값 입니다.")
        @Positive(message = "총 수량은 1 이상이어야 합니다.")
        Integer totalCount,

        @Schema(description = "판매 가능 여부", example = "true")
        boolean isSellable,

        @Schema(description = "대실 이용 시간", example = "4")
        @Min(value = 1, message = "이용 시간은 1 이상이어야 합니다.")
        Integer useTime
) {
    public ExternalInventorySyncData toSyncData() {
        return new ExternalInventorySyncData(
                saleDate,
                checkIn,
                checkOut,
                sellPrice,
                totalCount,
                isSellable,
                useTime
        );
    }
}
