package com.example.accommodation.service.mobile.validator;

import com.example.accommodation.controller.mobile.request.MobileReservationCreateRequest;
import com.example.accommodation.domain.Reservation;
import com.example.accommodation.domain.ReservationStatus;
import com.example.accommodation.global.error.BadRequestException;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MobileReservationValidator {

    private final DateRangeValidator dateRangeValidator;

    /**
     * <h4> 예약 생성 요청을 검증한다 </h4>
     * @param request {@link MobileReservationCreateRequest}
     */
    public void validateCreate(MobileReservationCreateRequest request) {
        dateRangeValidator.validate(request.checkIn(), request.checkOut());
    }

    /**
     * <h4> 예약 확정 가능 상태인지 검증한다 </h4>
     * @param reservation {@link Reservation}
     */
    public void validateConfirmable(Reservation reservation) {
        if (reservation.getStatus() != ReservationStatus.PREPARED) {
            throw new BadRequestException(
                    "예약 확정이 불가능한 상태입니다.",
                    new IllegalStateException("reservationStatus=" + reservation.getStatus())
            );
        }

        if (reservation.isExpired(LocalDateTime.now())) {
            throw new BadRequestException(
                    "만료된 예약입니다.",
                    new IllegalStateException("reservationId=" + reservation.getId())
            );
        }
    }

    /**
     * <h4> 예약 취소 가능 상태인지 검증한다 </h4>
     * @param reservation {@link Reservation}
     */
    public void validateCancelable(Reservation reservation) {
        if (reservation.getStatus() == ReservationStatus.CANCELED) {
            throw new BadRequestException(
                    "이미 취소된 예약입니다.",
                    new IllegalStateException("reservationStatus=" + reservation.getStatus())
            );
        }
    }
}
