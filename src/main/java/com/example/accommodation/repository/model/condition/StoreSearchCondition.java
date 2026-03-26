package com.example.accommodation.repository.model.condition;

import com.example.accommodation.controller.admin.request.AdminStoreListRequest;
import com.example.accommodation.controller.mobile.request.MobileStoreListRequest;
import java.util.Optional;
import lombok.Builder;

@Builder
public record StoreSearchCondition(
        String regionName,
        Long cursorId,
        int page,
        int size,
        java.time.LocalDate checkIn,
        java.time.LocalDate lastSaleDate,
        Integer guestCount
) {

    public static StoreSearchCondition fromMobile(MobileStoreListRequest request) {
        return StoreSearchCondition.builder()
                .regionName(request.region())
                .cursorId(request.cursor())
                .page(0)
                .size(request.size())
                .checkIn(request.checkIn())
                .lastSaleDate(request.checkOut().isAfter(request.checkIn()) ? request.checkOut().minusDays(1) : request.checkOut())
                .guestCount(request.guestCount())
                .build();
    }

    public static StoreSearchCondition fromAdmin(AdminStoreListRequest request) {
        return StoreSearchCondition.builder()
                .regionName(null)
                .cursorId(null)
                .page(Optional.ofNullable(request.page()).orElse(1))
                .size(Optional.ofNullable(request.size()).orElse(10))
                .checkIn(null)
                .lastSaleDate(null)
                .guestCount(null)
                .build();
    }
}
