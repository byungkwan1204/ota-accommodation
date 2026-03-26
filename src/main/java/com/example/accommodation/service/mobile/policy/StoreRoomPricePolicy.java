package com.example.accommodation.service.mobile.policy;

import com.example.accommodation.domain.SaleType;
import com.example.accommodation.repository.model.result.RatePlanInventoryResult;
import com.example.accommodation.repository.model.result.StoreRoomRatePlanSummaryResult;
import com.example.accommodation.repository.model.result.StoreRoomSummaryResult;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class StoreRoomPricePolicy {

    /**
     * <h4> 객실별 대실 및 숙박 가격을 계산한다 </h4>
     * @param rooms 객실 목록
     * @param inventories 인벤토리 목록
     * @param checkIn 체크인 일자
     * @param checkOut 체크아웃 일자
     * @return roomId -> {@link StoreRoomPriceResult}
     */
    public Map<Long, StoreRoomPriceResult> calculateRoomPrices(
            List<StoreRoomSummaryResult> rooms,
            List<RatePlanInventoryResult> inventories,
            LocalDate checkIn,
            LocalDate checkOut
    ) {
        Map<Long, List<RatePlanInventoryResult>> inventoriesByRatePlanId = inventories.stream()
                .collect(Collectors.groupingBy(RatePlanInventoryResult::ratePlanId));

        return rooms.stream()
                .collect(Collectors.toMap(
                        StoreRoomSummaryResult::roomId,
                        room -> StoreRoomPriceResult.builder()
                                .dayUse(minDayUsePrice(room.ratePlans(), inventoriesByRatePlanId, checkIn))
                                .stay(minStayPrice(room.ratePlans(), inventoriesByRatePlanId, checkIn, checkOut))
                                .build()
                ));
    }

    private DayUsePriceResult minDayUsePrice(
            List<StoreRoomRatePlanSummaryResult> ratePlans,
            Map<Long, List<RatePlanInventoryResult>> inventoriesByRatePlanId,
            LocalDate checkIn
    ) {
        return ratePlans.stream()
                .filter(ratePlan -> ratePlan.salesType() == SaleType.DAY_USE)
                .map(ratePlan -> toDayUsePrice(ratePlan, inventoriesByRatePlanId.get(ratePlan.ratePlanId()), checkIn))
                .filter(Objects::nonNull)
                .min(Comparator.comparing(DayUsePriceResult::price))
                .orElse(null);
    }

    private StayPriceResult minStayPrice(
            List<StoreRoomRatePlanSummaryResult> ratePlans,
            Map<Long, List<RatePlanInventoryResult>> inventoriesByRatePlanId,
            LocalDate checkIn,
            LocalDate checkOut
    ) {
        return ratePlans.stream()
                .filter(ratePlan -> ratePlan.salesType() == SaleType.STAY)
                .map(ratePlan -> toStayPrice(ratePlan, inventoriesByRatePlanId.get(ratePlan.ratePlanId()), checkIn, checkOut))
                .filter(Objects::nonNull)
                .min(Comparator.comparing(StayPriceResult::price))
                .orElse(null);
    }

    private DayUsePriceResult toDayUsePrice(
            StoreRoomRatePlanSummaryResult ratePlan,
            List<RatePlanInventoryResult> inventories,
            LocalDate checkIn
    ) {
        if (inventories == null || inventories.isEmpty()) {
            return null;
        }

        RatePlanInventoryResult inventory = inventories.stream()
                .filter(item -> item.saleDate().isEqual(checkIn))
                .min(Comparator.comparing(RatePlanInventoryResult::sellPrice))
                .orElse(null);

        if (inventory == null) {
            return null;
        }

        return DayUsePriceResult.builder()
                .ratePlanId(ratePlan.ratePlanId())
                .useTime(inventory.useTime())
                .price(inventory.sellPrice())
                .build();
    }

    private StayPriceResult toStayPrice(
            StoreRoomRatePlanSummaryResult ratePlan,
            List<RatePlanInventoryResult> inventories,
            LocalDate checkIn,
            LocalDate checkOut
    ) {
        if (inventories == null || inventories.isEmpty()) {
            return null;
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        Set<LocalDate> saleDates = inventories.stream()
                .map(RatePlanInventoryResult::saleDate)
                .collect(Collectors.toSet());

        boolean hasFullStayDates = checkIn.datesUntil(checkOut)
                .allMatch(saleDates::contains);

        if (!hasFullStayDates || saleDates.size() < nights) {
            return null;
        }

        List<RatePlanInventoryResult> sortedInventories = inventories.stream()
                .sorted(Comparator.comparing(RatePlanInventoryResult::saleDate))
                .toList();

        Integer totalPrice = sortedInventories.stream()
                .map(RatePlanInventoryResult::sellPrice)
                .reduce(0, Integer::sum);

        return StayPriceResult.builder()
                .ratePlanId(ratePlan.ratePlanId())
                .checkIn(sortedInventories.getFirst().checkIn())
                .checkOut(sortedInventories.getLast().checkOut())
                .price(totalPrice)
                .build();
    }
}
