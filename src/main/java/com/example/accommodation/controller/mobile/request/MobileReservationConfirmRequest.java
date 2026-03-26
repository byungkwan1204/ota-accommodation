package com.example.accommodation.controller.mobile.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "모바일 예약 확정 요청")
public record MobileReservationConfirmRequest(

        @Schema(description = "예약 ID", example = "1")
        @NotNull(message = "예약 ID는 필수 입력 값 입니다.")
        @Positive(message = "예약 ID는 1 이상이어야 합니다.")
        Long reservationId
) {
}
