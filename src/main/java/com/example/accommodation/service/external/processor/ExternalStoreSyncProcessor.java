package com.example.accommodation.service.external.processor;

import com.example.accommodation.domain.Inventory;
import com.example.accommodation.domain.RatePlan;
import com.example.accommodation.domain.Room;
import com.example.accommodation.domain.Store;
import com.example.accommodation.external.dto.ExternalInventorySyncData;
import com.example.accommodation.external.dto.ExternalRatePlanSyncData;
import com.example.accommodation.external.dto.ExternalRoomSyncData;
import com.example.accommodation.external.dto.ExternalStoreSyncData;
import com.example.accommodation.repository.InventoryCommandRepository;
import com.example.accommodation.repository.RatePlanCommandRepository;
import com.example.accommodation.repository.RoomCommandRepository;
import com.example.accommodation.repository.StoreCommandRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ExternalStoreSyncProcessor {

    private final StoreCommandRepository storeCommandRepository;
    private final RoomCommandRepository roomCommandRepository;
    private final RatePlanCommandRepository ratePlanCommandRepository;
    private final InventoryCommandRepository inventoryCommandRepository;

    /**
     * <h4> 외부 숙소를 upsert 한다 </h4>
     * @param externalStore 외부 숙소 데이터
     */
    public void syncStore(ExternalStoreSyncData externalStore) {
        Store store = upsertStore(externalStore);

        externalStore.rooms().forEach(externalRoom -> syncRoom(store, externalRoom));
    }

    public Store upsertStore(ExternalStoreSyncData externalStore) {
        return storeCommandRepository.findByExternalId(externalStore.externalId())
                .map(store -> {
                    store.syncExternal(
                            externalStore.name(),
                            externalStore.thumbnail(),
                            externalStore.description(),
                            externalStore.topRegionName(),
                            externalStore.subRegionName(),
                            externalStore.address()
                    );
                    return store;
                })
                .orElseGet(() -> storeCommandRepository.save(
                        createExternalStore(externalStore)
                ));
    }

    public void syncRoom(Store store, ExternalRoomSyncData externalRoom) {
        Room room = roomCommandRepository.findByStoreIdAndName(store.getId(), externalRoom.name())
                .map(foundRoom -> {
                    foundRoom.sync(
                            externalRoom.name(),
                            externalRoom.standardOccupancy(),
                            externalRoom.maxOccupancy()
                    );
                    return foundRoom;
                })
                .orElseGet(() -> roomCommandRepository.save(
                        createExternalRoom(store, externalRoom)
                ));

        externalRoom.ratePlans().forEach(externalRatePlan -> syncRatePlan(room, externalRatePlan));
    }

    public void syncRatePlan(Room room, ExternalRatePlanSyncData externalRatePlan) {
        RatePlan ratePlan = ratePlanCommandRepository.findByRoomIdAndSaleType(room.getId(), externalRatePlan.saleType())
                .map(foundRatePlan -> {
                    foundRatePlan.sync(externalRatePlan.isSellable());
                    return foundRatePlan;
                })
                .orElseGet(() -> ratePlanCommandRepository.save(
                        createExternalRatePlan(room, externalRatePlan)
                ));

        externalRatePlan.inventories().forEach(externalInventory -> syncInventory(ratePlan, externalInventory));
    }

    public void syncInventory(RatePlan ratePlan, ExternalInventorySyncData externalInventory) {
        inventoryCommandRepository.findByRatePlanIdAndSaleDate(ratePlan.getId(), externalInventory.saleDate())
                .ifPresentOrElse(
                        inventory -> updateExternalInventory(inventory, externalInventory),
                        () -> inventoryCommandRepository.save(
                                createExternalInventory(ratePlan, externalInventory)
                        )
                );
    }

    public Store createExternalStore(ExternalStoreSyncData externalStore) {
        return Store.createExternal(
                externalStore.externalId(),
                externalStore.name(),
                externalStore.thumbnail(),
                externalStore.description(),
                externalStore.topRegionName(),
                externalStore.subRegionName(),
                externalStore.address()
        );
    }

    public Room createExternalRoom(Store store, ExternalRoomSyncData externalRoom) {
        return Room.create(
                store,
                externalRoom.name(),
                externalRoom.standardOccupancy(),
                externalRoom.maxOccupancy()
        );
    }

    public RatePlan createExternalRatePlan(Room room, ExternalRatePlanSyncData externalRatePlan) {
        return RatePlan.create(
                room,
                externalRatePlan.saleType(),
                externalRatePlan.isSellable()
        );
    }

    public Inventory createExternalInventory(RatePlan ratePlan, ExternalInventorySyncData externalInventory) {
        return Inventory.create(
                ratePlan,
                externalInventory.saleDate(),
                externalInventory.checkIn(),
                externalInventory.checkOut(),
                externalInventory.sellPrice(),
                externalInventory.totalCount(),
                externalInventory.isSellable(),
                externalInventory.useTime()
        );
    }

    public void updateExternalInventory(Inventory inventory, ExternalInventorySyncData externalInventory) {
        inventory.sync(
                externalInventory.checkIn(),
                externalInventory.checkOut(),
                externalInventory.sellPrice(),
                externalInventory.totalCount(),
                externalInventory.isSellable(),
                externalInventory.useTime()
        );
    }
}
