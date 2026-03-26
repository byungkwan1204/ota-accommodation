package com.example.accommodation.repository.impl;

import static com.example.accommodation.domain.QReservation.reservation;

import com.example.accommodation.repository.ReservationRepository;
import com.example.accommodation.repository.model.condition.ReservationSearchCondition;
import com.example.accommodation.repository.model.result.AdminReservationResult;
import com.querydsl.core.types.Projections;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ReservationRepositoryImpl implements ReservationRepository {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<AdminReservationResult> findReservations(ReservationSearchCondition condition) {
        return jpaQueryFactory
                .select(
                        Projections.constructor(
                                AdminReservationResult.class,
                                reservation.id,
                                reservation.reservationNumber,
                                reservation.ratePlanId,
                                reservation.checkIn,
                                reservation.checkOut,
                                reservation.guestCount,
                                reservation.reserverName,
                                reservation.reserverPhone,
                                reservation.totalPrice,
                                reservation.status,
                                reservation.createdAt,
                                reservation.updatedAt
                        )
                )
                .from(reservation)
                .orderBy(reservation.id.desc())
                .offset((long) (condition.page() - 1) * condition.size())
                .limit(condition.size() + 1L)
                .fetch();
    }

    @Override
    public Optional<AdminReservationResult> findReservationById(Long reservationId) {
        return Optional.ofNullable(
                jpaQueryFactory
                        .select(
                                Projections.constructor(
                                        AdminReservationResult.class,
                                        reservation.id,
                                        reservation.reservationNumber,
                                        reservation.ratePlanId,
                                        reservation.checkIn,
                                        reservation.checkOut,
                                        reservation.guestCount,
                                        reservation.reserverName,
                                        reservation.reserverPhone,
                                        reservation.totalPrice,
                                        reservation.status,
                                        reservation.createdAt,
                                        reservation.updatedAt
                                )
                        )
                        .from(reservation)
                        .where(reservation.id.eq(reservationId))
                        .fetchOne()
        );
    }
}
