package com.example.accommodation.controller.external.request;

import com.example.accommodation.external.dto.ExternalRoomSyncData;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

@Schema(description = "외부 객실 웹훅 요청")
public record ExternalRoomWebhookRequest(
        @Schema(description = "객실명", example = "패밀리룸")
        @NotBlank(message = "객실명은 필수 입력 값 입니다.")
        String name,

        @Schema(description = "기준 인원", example = "2")
        @NotNull(message = "기준 인원은 필수 입력 값 입니다.")
        @Positive(message = "기준 인원은 1 이상이어야 합니다.")
        Integer standardOccupancy,

        @Schema(description = "최대 수용 인원", example = "4")
        @NotNull(message = "최대 수용 인원은 필수 입력 값 입니다.")
        @Positive(message = "최대 수용 인원은 1 이상이어야 합니다.")
        Integer maxOccupancy,

        @ArraySchema(schema = @Schema(implementation = ExternalRatePlanWebhookRequest.class))
        @NotEmpty(message = "요금 정책 목록은 1개 이상이어야 합니다.")
        List<@Valid ExternalRatePlanWebhookRequest> ratePlans
) {
    public ExternalRoomSyncData toSyncData() {
        return new ExternalRoomSyncData(
                name,
                standardOccupancy,
                maxOccupancy,
                ratePlans.stream()
                        .map(ExternalRatePlanWebhookRequest::toSyncData)
                        .toList()
        );
    }
}
