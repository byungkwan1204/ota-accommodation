package com.example.accommodation.controller.mobile.response;

import com.example.accommodation.domain.Reservation;
import com.example.accommodation.domain.ReservationStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Schema(description = "모바일 예약 생성 응답")
@Builder
public record MobileReservationCreateResponse(
        @Schema(description = "예약 ID", example = "1")
        Long reservationId,
        @Schema(description = "예약 번호", example = "RSV-123456")
        String reservationNumber,
        @Schema(description = "예약 상태", implementation = ReservationStatus.class)
        ReservationStatus status,
        @Schema(description = "총 예약 금액", example = "198000")
        Integer totalPrice
) {
    public static MobileReservationCreateResponse from(Reservation reservation) {
        return MobileReservationCreateResponse.builder()
                .reservationId(reservation.getId())
                .reservationNumber(reservation.getReservationNumber())
                .status(reservation.getStatus())
                .totalPrice(reservation.getTotalPrice())
                .build();
    }
}
