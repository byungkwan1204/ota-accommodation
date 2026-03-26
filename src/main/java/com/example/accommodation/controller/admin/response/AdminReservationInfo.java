package com.example.accommodation.controller.admin.response;

import com.example.accommodation.domain.ReservationStatus;
import com.example.accommodation.repository.model.result.AdminReservationResult;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Builder;

@Schema(description = "관리자 예약 정보")
@Builder
public record AdminReservationInfo(
        @Schema(description = "예약 ID", example = "1")
        Long reservationId,
        @Schema(description = "예약 번호", example = "RSV-123456")
        String reservationNumber,
        @Schema(description = "요금제 ID", example = "2001")
        Long ratePlanId,
        @Schema(description = "예약 상태", implementation = ReservationStatus.class)
        ReservationStatus status,
        @Schema(description = "체크인 일자")
        LocalDate checkIn,
        @Schema(description = "체크아웃 일자")
        LocalDate checkOut,
        @Schema(description = "총 금액", example = "198000")
        Integer totalPrice,
        @Schema(description = "생성일시")
        LocalDateTime createdAt
) {
    public static AdminReservationInfo from(AdminReservationResult reservation) {
        return AdminReservationInfo.builder()
                .reservationId(reservation.reservationId())
                .reservationNumber(reservation.reservationNumber())
                .ratePlanId(reservation.ratePlanId())
                .status(reservation.status())
                .checkIn(reservation.checkIn())
                .checkOut(reservation.checkOut())
                .totalPrice(reservation.totalPrice())
                .createdAt(reservation.createdAt())
                .build();
    }
}
