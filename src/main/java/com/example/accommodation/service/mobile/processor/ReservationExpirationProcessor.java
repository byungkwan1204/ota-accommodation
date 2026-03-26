package com.example.accommodation.service.mobile.processor;

import com.example.accommodation.domain.Reservation;
import com.example.accommodation.domain.ReservationStatus;
import com.example.accommodation.repository.ReservationCommandRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReservationExpirationProcessor {

    private final ReservationCommandRepository reservationCommandRepository;
    private final InventoryReservationProcessor inventoryReservationProcessor;
    private final ExternalReservationProcessor externalReservationProcessor;

    /**
     * <h4> 만료된 가예약을 처리한다 </h4>
     * @param reservationId 예약 ID
     */
    @Transactional
    public void expireReservation(Long reservationId) {
        Reservation reservation = reservationCommandRepository.findById(reservationId).orElse(null);

        if (reservation == null) {
            return;
        }

        if (reservation.getStatus() != ReservationStatus.PREPARED) {
            return;
        }

        if (!reservation.isExpired(LocalDateTime.now())) {
            return;
        }

        // 만료된 가예약에 대한 재고를 원복한다.
        inventoryReservationProcessor.restoreInventories(
                reservation.getRatePlanId(),
                reservation.getCheckIn(),
                reservation.getCheckOut()
        );

        // 외부 OTA 예약이 존재하면 취소 요청을 전달한다.
        externalReservationProcessor.cancelReservation(reservation);

        // 예약 상태를 취소로 변경한다.
        reservation.cancel();
        reservationCommandRepository.save(reservation);
    }
}
