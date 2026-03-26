package com.example.accommodation.controller.admin.response;

import com.example.accommodation.domain.ReservationStatus;
import com.example.accommodation.repository.model.result.AdminReservationResult;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Builder;

@Schema(description = "관리자 예약 상세 조회 응답")
@Builder
public record AdminReservationDetailResponse(
        @Schema(description = "예약 ID", example = "1")
        Long reservationId,
        @Schema(description = "예약 번호", example = "RSV-123456")
        String reservationNumber,
        @Schema(description = "요금제 ID", example = "2001")
        Long ratePlanId,
        @Schema(description = "체크인 일자")
        LocalDate checkIn,
        @Schema(description = "체크아웃 일자")
        LocalDate checkOut,
        @Schema(description = "인원 수", example = "2")
        Integer guestCount,
        @Schema(description = "예약자명", example = "홍길동")
        String reserverName,
        @Schema(description = "예약자 연락처", example = "01012345678")
        String reserverPhone,
        @Schema(description = "총 금액", example = "198000")
        Integer totalPrice,
        @Schema(description = "예약 상태", implementation = ReservationStatus.class)
        ReservationStatus status,
        @Schema(description = "생성일시")
        LocalDateTime createdAt,
        @Schema(description = "수정일시")
        LocalDateTime updatedAt
) {
    public static AdminReservationDetailResponse from(AdminReservationResult reservation) {
        return AdminReservationDetailResponse.builder()
                .reservationId(reservation.reservationId())
                .reservationNumber(reservation.reservationNumber())
                .ratePlanId(reservation.ratePlanId())
                .checkIn(reservation.checkIn())
                .checkOut(reservation.checkOut())
                .guestCount(reservation.guestCount())
                .reserverName(reservation.reserverName())
                .reserverPhone(reservation.reserverPhone())
                .totalPrice(reservation.totalPrice())
                .status(reservation.status())
                .createdAt(reservation.createdAt())
                .updatedAt(reservation.updatedAt())
                .build();
    }
}
