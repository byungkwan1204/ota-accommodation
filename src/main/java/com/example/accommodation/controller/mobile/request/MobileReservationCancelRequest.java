package com.example.accommodation.controller.mobile.request;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "모바일 예약 취소 요청")
public record MobileReservationCancelRequest(
        @Schema(description = "취소 사유", example = "일정 변경")
        String cancelReason
) {
}
