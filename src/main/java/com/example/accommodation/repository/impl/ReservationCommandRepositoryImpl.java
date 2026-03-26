package com.example.accommodation.repository.impl;

import static com.example.accommodation.domain.QReservation.reservation;

import com.example.accommodation.domain.Reservation;
import com.example.accommodation.domain.ReservationStatus;
import com.example.accommodation.repository.ReservationCommandRepository;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ReservationCommandRepositoryImpl implements ReservationCommandRepository {

    private final EntityManager entityManager;
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Reservation save(Reservation reservation) {
        if (reservation.getId() == null) {
            entityManager.persist(reservation);
            return reservation;
        }

        return entityManager.merge(reservation);
    }

    @Override
    public Optional<Reservation> findById(Long reservationId) {
        return Optional.ofNullable(entityManager.find(Reservation.class, reservationId));
    }

    @Override
    public List<Long> findExpiredPreparedReservationIds(LocalDateTime now) {
        return jpaQueryFactory.select(reservation.id)
                .from(reservation)
                .where(
                        reservation.status.eq(ReservationStatus.PREPARED),
                        reservation.expiresAt.loe(now)
                )
                .fetch();
    }
}
