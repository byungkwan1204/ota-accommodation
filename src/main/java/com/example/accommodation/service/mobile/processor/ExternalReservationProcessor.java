package com.example.accommodation.service.mobile.processor;

import com.example.accommodation.domain.Reservation;
import com.example.accommodation.external.client.ExternalSupplierClient;
import com.example.accommodation.external.dto.ExternalReservationResult;
import com.example.accommodation.global.error.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ExternalReservationProcessor {

    private final ExternalSupplierClient externalSupplierClient;

    /**
     * <h4> 외부 OTA 예약을 생성한다 </h4>
     * @param reservation {@link Reservation}
     * @return 외부 예약 ID
     */
    public String createReservation(Reservation reservation) {
        if (!reservation.isExternalStoreReservation()) {
            return null;
        }

        try {
            ExternalReservationResult result = externalSupplierClient.createReservation(
                    reservation.getExternalStoreId(),
                    reservation.getReservationNumber(),
                    reservation.getCheckIn(),
                    reservation.getCheckOut(),
                    reservation.getGuestCount(),
                    reservation.getReserverName(),
                    reservation.getReserverPhone()
            );

            return result.externalReservationId();
        } catch (Exception exception) {
            throw new BadRequestException("외부 예약 생성에 실패했습니다.", exception);
        }
    }

    /**
     * <h4> 외부 OTA 예약을 취소한다 </h4>
     * @param reservation {@link Reservation}
     */
    public void cancelReservation(Reservation reservation) {
        if (!reservation.isExternalStoreReservation()) {
            return;
        }

        if (reservation.getExternalReservationId() == null || reservation.getExternalReservationId().isBlank()) {
            return;
        }

        try {
            externalSupplierClient.cancelReservation(reservation.getExternalReservationId());
        } catch (Exception exception) {
            throw new BadRequestException("외부 예약 취소에 실패했습니다.", exception);
        }
    }
}
