package com.example.accommodation.repository;

import com.example.accommodation.domain.Reservation;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReservationCommandRepository {

    /**
     * <h4> 예약을 저장한다 </h4>
     * @param reservation 예약
     * @return {@link Reservation}
     */
    Reservation save(Reservation reservation);

    /**
     * <h4> 예약을 조회한다 </h4>
     * @param reservationId 예약 ID
     * @return {@link Reservation}
     */
    Optional<Reservation> findById(Long reservationId);

    /**
     * <h4> 만료된 예약 준비 상태 예약 ID 목록을 조회한다 </h4>
     * @param now 현재 시각
     * @return 예약 ID 목록
     */
    List<Long> findExpiredPreparedReservationIds(LocalDateTime now);
}
