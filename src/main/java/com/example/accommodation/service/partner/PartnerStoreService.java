package com.example.accommodation.service.partner;

import com.example.accommodation.controller.partner.request.PartnerInventoryCreateRequest;
import com.example.accommodation.controller.partner.request.PartnerRatePlanCreateRequest;
import com.example.accommodation.controller.partner.request.PartnerRoomCreateRequest;
import com.example.accommodation.controller.partner.request.PartnerStoreCreateRequest;
import com.example.accommodation.controller.partner.response.PartnerInventoryCreateResponse;
import com.example.accommodation.controller.partner.response.PartnerRatePlanCreateResponse;
import com.example.accommodation.controller.partner.response.PartnerRoomCreateResponse;
import com.example.accommodation.controller.partner.response.PartnerStoreCreateResponse;
import com.example.accommodation.domain.Inventory;
import com.example.accommodation.domain.RatePlan;
import com.example.accommodation.domain.Room;
import com.example.accommodation.domain.Store;
import com.example.accommodation.global.error.NotFoundException;
import com.example.accommodation.repository.InventoryCommandRepository;
import com.example.accommodation.repository.RatePlanCommandRepository;
import com.example.accommodation.repository.RoomCommandRepository;
import com.example.accommodation.repository.StoreCommandRepository;
import com.example.accommodation.service.partner.validator.PartnerInventoryValidator;
import com.example.accommodation.service.partner.validator.PartnerRoomValidator;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PartnerStoreService {

    private final StoreCommandRepository storeCommandRepository;
    private final RoomCommandRepository roomCommandRepository;
    private final RatePlanCommandRepository ratePlanCommandRepository;
    private final InventoryCommandRepository inventoryCommandRepository;
    private final PartnerRoomValidator partnerRoomValidator;
    private final PartnerInventoryValidator partnerInventoryValidator;

    /**
     * <h4> 파트너 숙소를 등록한다 </h4>
     * @param request {@link PartnerStoreCreateRequest}
     * @return {@link PartnerStoreCreateResponse}
     */
    @Transactional
    public PartnerStoreCreateResponse createStore(PartnerStoreCreateRequest request) {
        // 숙소 엔티티를 생성한다.
        Store store = Store.create(
                request.name(),
                request.thumbnail(),
                request.description(),
                request.topRegionName(),
                request.subRegionName(),
                request.address()
        );

        // 숙소를 저장한다.
        Store savedStore = storeCommandRepository.save(store);

        // 응답을 조립한다.
        return PartnerStoreCreateResponse.from(savedStore);
    }

    /**
     * <h4> 파트너 객실을 등록한다 </h4>
     * @param request {@link PartnerRoomCreateRequest}
     * @return {@link PartnerRoomCreateResponse}
     */
    @Transactional
    public PartnerRoomCreateResponse createRoom(PartnerRoomCreateRequest request) {
        // 숙소를 조회한다.
        Store store = storeCommandRepository.findStableById(request.storeId())
                .orElseThrow(() -> new NotFoundException(
                        "숙소를 찾을 수 없습니다.",
                        new IllegalArgumentException("storeId=" + request.storeId())
                ));

        // 객실 생성 조건을 검증한다.
        partnerRoomValidator.validateCreate(request);

        // 객실 엔티티를 생성한다.
        Room room = Room.create(
                store,
                request.name(),
                request.standardOccupancy(),
                request.maxOccupancy()
        );

        // 객실을 저장한다.
        Room savedRoom = roomCommandRepository.save(room);

        // 응답을 조립한다.
        return PartnerRoomCreateResponse.from(savedRoom);
    }

    /**
     * <h4> 파트너 요금 정책을 등록한다 </h4>
     * @param request {@link PartnerRatePlanCreateRequest}
     * @return {@link PartnerRatePlanCreateResponse}
     */
    @Transactional
    public PartnerRatePlanCreateResponse createRatePlan(PartnerRatePlanCreateRequest request) {
        // 객실을 조회한다.
        Room room = roomCommandRepository.findStableById(request.roomId())
                .orElseThrow(() -> new NotFoundException(
                        "객실을 찾을 수 없습니다.",
                        new IllegalArgumentException("roomId=" + request.roomId())
                ));

        // 요금제 엔티티를 생성한다.
        RatePlan ratePlan = RatePlan.create(
                room,
                request.saleType(),
                request.isSellable()
        );

        // 요금제를 저장한다.
        RatePlan savedRatePlan = ratePlanCommandRepository.save(ratePlan);

        // 응답을 조립한다.
        return PartnerRatePlanCreateResponse.from(savedRatePlan);
    }

    /**
     * <h4> 파트너 날짜별 재고를 등록한다 </h4>
     * @param request {@link PartnerInventoryCreateRequest}
     * @return {@link PartnerInventoryCreateResponse}
     */
    @Transactional
    public PartnerInventoryCreateResponse createInventory(PartnerInventoryCreateRequest request) {
        // 요금제를 조회한다.
        RatePlan ratePlan = ratePlanCommandRepository.findStableById(request.ratePlanId())
                .orElseThrow(() -> new NotFoundException(
                        "요금 정책을 찾을 수 없습니다.",
                        new IllegalArgumentException("ratePlanId=" + request.ratePlanId())
                ));

        // 재고 생성 조건을 검증한다.
        partnerInventoryValidator.validateCreate(ratePlan, request);

        // 인벤토리 엔티티를 생성한다.
        Inventory inventory = Inventory.create(
                ratePlan,
                request.saleDate(),
                request.checkIn(),
                request.checkOut(),
                request.sellPrice(),
                request.totalCount(),
                request.isSellable(),
                request.useTime()
        );

        // 인벤토리를 저장한다.
        Inventory savedInventory = inventoryCommandRepository.save(inventory);

        // 응답을 조립한다.
        return PartnerInventoryCreateResponse.from(savedInventory);
    }
}
