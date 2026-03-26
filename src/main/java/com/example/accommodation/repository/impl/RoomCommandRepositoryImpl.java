package com.example.accommodation.repository.impl;

import static com.example.accommodation.domain.QRoom.room;

import com.example.accommodation.domain.Room;
import com.example.accommodation.domain.RoomStatus;
import com.example.accommodation.repository.RoomCommandRepository;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class RoomCommandRepositoryImpl implements RoomCommandRepository {

    private final EntityManager entityManager;
    private final JPAQueryFactory jpaQueryFactory;

    @Override
    public Room save(Room room) {
        if (room.getId() == null) {
            entityManager.persist(room);
            return room;
        }

        return entityManager.merge(room);
    }

    @Override
    public Optional<Room> findByStoreIdAndName(Long storeId, String roomName) {
        return Optional.ofNullable(
                jpaQueryFactory.selectFrom(room)
                        .where(
                                room.store.id.eq(storeId),
                                room.name.eq(roomName)
                        )
                        .fetchOne()
        );
    }

    @Override
    public Optional<Room> findStableById(Long roomId) {
        return Optional.ofNullable(
                jpaQueryFactory.selectFrom(room)
                        .where(
                                room.id.eq(roomId),
                                room.status.eq(RoomStatus.STABLE)
                        )
                        .fetchOne()
        );
    }
}
