package com.example.accommodation.repository;

import com.example.accommodation.domain.Room;
import java.util.Optional;

public interface RoomCommandRepository {

    /**
     * <h4> 객실을 저장한다 </h4>
     * @param room 객실
     * @return {@link Room}
     */
    Room save(Room room);

    /**
     * <h4> 숙소와 객실명으로 객실을 조회한다 </h4>
     * @param storeId 숙소 ID
     * @param roomName 객실명
     * @return {@link Room}
     */
    Optional<Room> findByStoreIdAndName(Long storeId, String roomName);

    /**
     * <h4> 정상 상태 객실을 조회한다 </h4>
     * @param roomId 객실 ID
     * @return {@link Room}
     */
    Optional<Room> findStableById(Long roomId);
}
