package com.example.accommodation.controller.mobile.response;

import com.example.accommodation.domain.Reservation;
import com.example.accommodation.domain.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Schema(description = "모바일 예약 확정 응답")
@Builder
public record MobileReservationConfirmResponse(
        @Schema(description = "예약 ID", example = "1")
        Long reservationId,
        @Schema(description = "예약 상태", implementation = ReservationStatus.class)
        ReservationStatus status,
        @Schema(description = "메시지", example = "예약이 확정되었습니다.")
        String message
) {
    public static MobileReservationConfirmResponse from(Reservation reservation) {
        return MobileReservationConfirmResponse.builder()
                .reservationId(reservation.getId())
                .status(reservation.getStatus())
                .message("예약이 확정되었습니다.")
                .build();
    }
}
