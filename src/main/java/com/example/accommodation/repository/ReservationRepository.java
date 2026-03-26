package com.example.accommodation.repository;

import com.example.accommodation.repository.model.condition.ReservationSearchCondition;
import com.example.accommodation.repository.model.result.AdminReservationResult;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository {

    /**
     * <h4> 관리자 예약 목록을 조회한다 </h4>
     * @param condition {@link ReservationSearchCondition}
     * @return {@link AdminReservationResult}
     */
    List<AdminReservationResult> findReservations(ReservationSearchCondition condition);

    /**
     * <h4> 관리자 예약 단건을 조회한다 </h4>
     * @param reservationId 예약 ID
     * @return {@link AdminReservationResult}
     */
    Optional<AdminReservationResult> findReservationById(Long reservationId);
}
