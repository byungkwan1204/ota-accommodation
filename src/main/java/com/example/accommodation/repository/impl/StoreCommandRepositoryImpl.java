package com.example.accommodation.repository.impl;

import static com.example.accommodation.domain.QStore.store;

import com.example.accommodation.domain.Store;
import com.example.accommodation.domain.StoreStatus;
import com.example.accommodation.repository.StoreCommandRepository;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class StoreCommandRepositoryImpl implements StoreCommandRepository {

    private final EntityManager entityManager;
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Store save(Store store) {
        if (store.getId() == null) {
            entityManager.persist(store);
            return store;
        }

        return entityManager.merge(store);
    }

    @Override
    public Optional<Store> findByExternalId(String externalId) {
        return Optional.ofNullable(
                jpaQueryFactory.selectFrom(store)
                        .where(store.externalId.eq(externalId))
                        .fetchOne()
        );
    }

    @Override
    public Optional<Store> findStableById(Long storeId) {
        return Optional.ofNullable(
                jpaQueryFactory.selectFrom(store)
                        .where(
                                store.id.eq(storeId),
                                store.status.eq(StoreStatus.STABLE)
                        )
                        .fetchOne()
        );
    }
}
