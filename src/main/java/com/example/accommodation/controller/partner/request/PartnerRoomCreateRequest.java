package com.example.accommodation.controller.partner.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "파트너 객실 등록 요청")
public record PartnerRoomCreateRequest(

        @Schema(description = "숙소 ID", example = "101")
        @NotNull(message = "숙소 ID는 필수 입력 값 입니다.")
        @Positive(message = "숙소 ID는 1 이상이어야 합니다.")
        Long storeId,

        @Schema(description = "객실명", example = "스탠다드 더블")
        @NotBlank(message = "객실명은 필수 입력 값 입니다.")
        String name,

        @Schema(description = "기준 인원", example = "2")
        @NotNull(message = "기준 인원은 필수 입력 값 입니다.")
        @Positive(message = "기준 인원은 1 이상이어야 합니다.")
        Integer standardOccupancy,

        @Schema(description = "최대 수용 인원", example = "4")
        @NotNull(message = "최대 수용 인원은 필수 입력 값 입니다.")
        @Positive(message = "최대 수용 인원은 1 이상이어야 합니다.")
        Integer maxOccupancy
) {
}
