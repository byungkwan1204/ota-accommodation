package com.example.accommodation.repository.impl;

import static com.example.accommodation.domain.QInventory.inventory;

import com.example.accommodation.domain.Inventory;
import com.example.accommodation.domain.InventoryStatus;
import com.example.accommodation.repository.InventoryCommandRepository;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class InventoryCommandRepositoryImpl implements InventoryCommandRepository {

    private final EntityManager entityManager;
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Inventory save(Inventory inventory) {
        if (inventory.getId() == null) {
            entityManager.persist(inventory);
            return inventory;
        }

        return entityManager.merge(inventory);
    }

    @Override
    public Optional<Inventory> findByRatePlanIdAndSaleDate(Long ratePlanId, LocalDate saleDate) {
        return Optional.ofNullable(
                jpaQueryFactory.selectFrom(inventory)
                        .where(
                                inventory.ratePlan.id.eq(ratePlanId),
                                inventory.saleDate.eq(saleDate)
                        )
                        .fetchOne()
        );
    }

    @Override
    public boolean existsByRatePlanIdAndSaleDate(Long ratePlanId, LocalDate saleDate) {
        return jpaQueryFactory
                .selectOne()
                .from(inventory)
                .where(
                        inventory.ratePlan.id.eq(ratePlanId),
                        inventory.saleDate.eq(saleDate)
                )
                .fetchFirst() != null;
    }

    @Override
    public List<Inventory> findSellableInventories(Long ratePlanId, LocalDate checkIn, LocalDate checkOut) {
        return jpaQueryFactory.selectFrom(inventory)
                .where(
                        inventory.ratePlan.id.eq(ratePlanId),
                        inventory.status.eq(InventoryStatus.STABLE),
                        inventory.isSellable.isTrue(),
                        inventory.remainCount.gt(0),
                        inventory.saleDate.goe(checkIn),
                        inventory.saleDate.lt(checkOut)
                )
                .orderBy(inventory.saleDate.asc())
                .fetch();
    }

    @Override
    public long decreaseRemainCount(Long ratePlanId, LocalDate checkIn, LocalDate checkOut) {
        return jpaQueryFactory
                .update(inventory)
                .set(inventory.remainCount, inventory.remainCount.subtract(1))
                .set(inventory.soldCount, inventory.soldCount.add(1))
                .where(
                        inventory.ratePlan.id.eq(ratePlanId),
                        inventory.saleDate.goe(checkIn),
                        inventory.saleDate.lt(checkOut),
                        inventory.status.eq(InventoryStatus.STABLE),
                        inventory.isSellable.isTrue(),
                        inventory.remainCount.gt(0)
                )
                .execute();
    }

    @Override
    public long restoreRemainCount(Long ratePlanId, LocalDate checkIn, LocalDate checkOut) {
        return jpaQueryFactory
                .update(inventory)
                .set(inventory.remainCount, inventory.remainCount.add(1))
                .set(inventory.soldCount, inventory.soldCount.subtract(1))
                .where(
                        inventory.ratePlan.id.eq(ratePlanId),
                        inventory.saleDate.goe(checkIn),
                        inventory.saleDate.lt(checkOut),
                        inventory.status.eq(InventoryStatus.STABLE),
                        inventory.soldCount.gt(0)
                )
                .execute();
    }
}
