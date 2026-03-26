package com.example.accommodation.repository.model.condition;

import com.example.accommodation.controller.admin.request.AdminReservationListRequest;
import lombok.Builder;

@Builder
public record ReservationSearchCondition(
        int page,
        int size
) {

    public static ReservationSearchCondition fromAdmin(AdminReservationListRequest request) {
        int page = request.page() == null ? 1 : request.page();
        int size = request.size() == null ? 20 : request.size();

        return ReservationSearchCondition.builder()
                .page(page)
                .size(size)
                .build();
    }
}
