package com.example.accommodation.controller.admin.response;

import com.example.accommodation.repository.model.result.AdminReservationResult;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Builder;

@Schema(description = "관리자 예약 목록 조회 응답")
@Builder
public record AdminReservationListResponse(
        @ArraySchema(schema = @Schema(implementation = AdminReservationInfo.class))
        List<AdminReservationInfo> reservations,
        @Schema(description = "현재 페이지", example = "1")
        int page,
        @Schema(description = "조회 건수", example = "20")
        int size,
        @Schema(description = "다음 페이지 존재 여부", example = "true")
        boolean hasNext
) {
    public static AdminReservationListResponse from(
            List<AdminReservationResult> reservations,
            int page,
            int size,
            boolean hasNext
    ) {
        return AdminReservationListResponse.builder()
                .reservations(reservations.stream().map(AdminReservationInfo::from).toList())
                .page(page)
                .size(size)
                .hasNext(hasNext)
                .build();
    }
}
