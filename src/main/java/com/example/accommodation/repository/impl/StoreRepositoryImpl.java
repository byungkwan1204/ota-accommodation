package com.example.accommodation.repository.impl;

import static com.example.accommodation.domain.QRatePlan.ratePlan;
import static com.example.accommodation.domain.QRoom.room;
import static com.example.accommodation.domain.QStore.store;
import com.example.accommodation.domain.RatePlanStatus;
import com.example.accommodation.domain.RoomStatus;
import com.example.accommodation.domain.StoreStatus;
import com.example.accommodation.repository.StoreRepository;
import com.example.accommodation.repository.model.condition.StoreSearchCondition;
import com.example.accommodation.repository.model.result.AdminStoreResult;
import com.example.accommodation.repository.model.result.StoreResult;
import com.example.accommodation.repository.model.result.StoreRoomRatePlanRowResult;
import com.example.accommodation.repository.model.result.StoreRoomRatePlanSummaryResult;
import com.example.accommodation.repository.model.result.StoreRoomSummaryResult;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQueryFactory;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

@Repository
@RequiredArgsConstructor
public class StoreRepositoryImpl implements StoreRepository {

    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public List<StoreResult> findStoresByCondition(StoreSearchCondition condition) {
        return jpaQueryFactory
                .select(
                        Projections.constructor(
                                StoreResult.class,
                                store.id,
                                store.name,
                                store.thumbnail,
                                store.description,
                                store.topRegionName,
                                store.subRegionName,
                                store.address,
                                Expressions.nullExpression(Integer.class),
                                Expressions.nullExpression(Integer.class)
                        )
                )
                .from(store)
                .where(
                        store.status.eq(StoreStatus.STABLE),
                        regionEq(condition.regionName()),
                        cursorLt(condition.cursorId())
                )
                .orderBy(store.id.desc())
                .limit(condition.size() + 1L)
                .fetch();
    }

    @Override
    public Optional<StoreResult> findStoreById(Long storeId) {
        return Optional.ofNullable(
                jpaQueryFactory
                        .select(
                                Projections.constructor(
                                        StoreResult.class,
                                        store.id,
                                        store.name,
                                        store.thumbnail,
                                        store.description,
                                        store.topRegionName,
                                        store.subRegionName,
                                        store.address,
                                        Expressions.nullExpression(Integer.class),
                                        Expressions.nullExpression(Integer.class)
                                )
                        )
                        .from(store)
                        .where(
                                store.id.eq(storeId),
                                store.status.eq(StoreStatus.STABLE)
                        )
                        .fetchOne()
        );
    }

    @Override
    public List<AdminStoreResult> findAdminStores(StoreSearchCondition condition) {
        return jpaQueryFactory
                .select(
                        Projections.constructor(
                                AdminStoreResult.class,
                                store.id,
                                store.externalId,
                                store.storeType,
                                store.name,
                                store.thumbnail,
                                store.description,
                                store.topRegionName,
                                store.subRegionName,
                                store.address,
                                store.status,
                                store.createdAt,
                                store.updatedAt
                        )
                )
                .from(store)
                .orderBy(store.id.desc())
                .offset((long) (condition.page() - 1) * condition.size())
                .limit(condition.size() + 1L)
                .fetch();
    }

    @Override
    public Optional<AdminStoreResult> findAdminStoreById(Long storeId) {
        return Optional.ofNullable(
                jpaQueryFactory
                        .select(
                                Projections.constructor(
                                        AdminStoreResult.class,
                                        store.id,
                                        store.externalId,
                                        store.storeType,
                                        store.name,
                                        store.thumbnail,
                                        store.description,
                                        store.topRegionName,
                                        store.subRegionName,
                                        store.address,
                                        store.status,
                                        store.createdAt,
                                        store.updatedAt
                                )
                        )
                        .from(store)
                        .where(store.id.eq(storeId))
                        .fetchOne()
        );
    }

    @Override
    public List<StoreRoomSummaryResult> findStoreRooms(Long storeId, Integer guestCount) {
        List<StoreRoomRatePlanRowResult> rows = jpaQueryFactory
                .select(
                        Projections.constructor(
                                StoreRoomRatePlanRowResult.class,
                                room.id,
                                room.status.stringValue(),
                                room.name,
                                room.standardOccupancy,
                                room.maxOccupancy,
                                ratePlan.id,
                                ratePlan.saleType,
                                ratePlan.status.stringValue()
                        )
                )
                .from(room)
                .leftJoin(ratePlan).on(ratePlan.room.eq(room))
                .where(
                        room.store.id.eq(storeId),
                        room.status.eq(RoomStatus.STABLE),
                        guestCountLoe(guestCount),
                        ratePlan.id.isNull()
                                .or(ratePlan.status.eq(RatePlanStatus.STABLE)
                                        .and(ratePlan.isSellable.isTrue()))
                )
                .orderBy(room.id.asc(), ratePlan.id.asc())
                .fetch();

        return rows.stream()
                .collect(Collectors.groupingBy(StoreRoomRatePlanRowResult::roomId))
                .values()
                .stream()
                .map(roomRows -> {
                    StoreRoomRatePlanRowResult firstRow = roomRows.getFirst();

                    List<StoreRoomRatePlanSummaryResult> ratePlans = roomRows.stream()
                            .filter(row -> row.ratePlanId() != null)
                            .map(row -> new StoreRoomRatePlanSummaryResult(
                                    row.ratePlanId(),
                                    row.salesType(),
                                    row.ratePlanStatus()
                            ))
                            .toList();

                    return new StoreRoomSummaryResult(
                            firstRow.roomId(),
                            firstRow.roomStatus(),
                            firstRow.roomName(),
                            firstRow.standardOccupancy(),
                            firstRow.maxOccupancy(),
                            ratePlans
                    );
                })
                .toList();
    }

    private com.querydsl.core.types.dsl.BooleanExpression regionEq(String region) {
        return StringUtils.hasText(region) ? store.topRegionName.eq(region) : null;
    }

    private com.querydsl.core.types.dsl.BooleanExpression cursorLt(Long cursor) {
        return cursor != null ? store.id.lt(cursor) : null;
    }

    private com.querydsl.core.types.dsl.BooleanExpression guestCountLoe(Integer guestCount) {
        return guestCount != null ? room.maxOccupancy.goe(guestCount) : null;
    }
}
