package com.example.accommodation.scheduler;

import com.example.accommodation.service.mobile.MobileReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReservationExpirationScheduler {

    private final MobileReservationService mobileReservationService;

    /**
     * <h4> 만료된 가예약을 주기적으로 정리한다 </h4>
     */
    @Scheduled(fixedDelay = 60000)
    public void expirePreparedReservations() {
        mobileReservationService.expirePreparedReservations();
    }
}
