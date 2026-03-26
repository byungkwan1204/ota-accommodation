package com.example.accommodation.repository.model.result;

import com.example.accommodation.domain.ReservationStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record AdminReservationResult(
        Long reservationId,
        String reservationNumber,
        Long ratePlanId,
        LocalDate checkIn,
        LocalDate checkOut,
        Integer guestCount,
        String reserverName,
        String reserverPhone,
        Integer totalPrice,
        ReservationStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
