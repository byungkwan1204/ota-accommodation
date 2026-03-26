package com.example.accommodation.repository.impl;

import static com.example.accommodation.domain.QRatePlan.ratePlan;

import com.example.accommodation.domain.RatePlan;
import com.example.accommodation.domain.RatePlanStatus;
import com.example.accommodation.domain.SaleType;
import com.example.accommodation.repository.RatePlanCommandRepository;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RatePlanCommandRepositoryImpl implements RatePlanCommandRepository {

    private final EntityManager entityManager;
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public RatePlan save(RatePlan ratePlan) {
        if (ratePlan.getId() == null) {
            entityManager.persist(ratePlan);
            return ratePlan;
        }

        return entityManager.merge(ratePlan);
    }

    @Override
    public Optional<RatePlan> findByRoomIdAndSaleType(Long roomId, SaleType saleType) {
        return Optional.ofNullable(
                jpaQueryFactory.selectFrom(ratePlan)
                        .where(
                                ratePlan.room.id.eq(roomId),
                                ratePlan.saleType.eq(saleType)
                        )
                        .fetchOne()
        );
    }

    @Override
    public Optional<RatePlan> findStableById(Long ratePlanId) {
        return Optional.ofNullable(
                jpaQueryFactory.selectFrom(ratePlan)
                        .where(
                                ratePlan.id.eq(ratePlanId),
                                ratePlan.status.eq(RatePlanStatus.STABLE)
                        )
                        .fetchOne()
        );
    }
}
