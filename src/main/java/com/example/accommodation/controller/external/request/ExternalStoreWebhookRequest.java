package com.example.accommodation.controller.external.request;

import com.example.accommodation.external.dto.ExternalStoreSyncData;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@Schema(description = "외부 숙소 웹훅 요청")
public record ExternalStoreWebhookRequest(
        @Schema(description = "외부 숙소 ID", example = "EXT-STORE-1001")
        @NotBlank(message = "외부 숙소 ID는 필수 입력 값 입니다.")
        String externalId,

        @Schema(description = "숙소명", example = "외부 연동 도심 호텔")
        @NotBlank(message = "숙소명은 필수 입력 값 입니다.")
        String name,

        @Schema(description = "썸네일 URL", example = "https://cdn.example.com/external/store-1001.jpg")
        String thumbnail,

        @Schema(description = "숙소 설명", example = "외부 공급사에서 연동된 숙소")
        String description,

        @Schema(description = "상위 지역", example = "서울")
        @NotBlank(message = "상위 지역은 필수 입력 값 입니다.")
        String topRegionName,

        @Schema(description = "하위 지역", example = "중구")
        @NotBlank(message = "하위 지역은 필수 입력 값 입니다.")
        String subRegionName,

        @Schema(description = "주소", example = "서울특별시 중구 세종대로 1")
        @NotBlank(message = "주소는 필수 입력 값 입니다.")
        String address,

        @ArraySchema(schema = @Schema(implementation = ExternalRoomWebhookRequest.class))
        @NotEmpty(message = "객실 목록은 1개 이상이어야 합니다.")
        List<@Valid ExternalRoomWebhookRequest> rooms
) {
    public ExternalStoreSyncData toSyncData() {
        return new ExternalStoreSyncData(
                externalId,
                name,
                thumbnail,
                description,
                topRegionName,
                subRegionName,
                address,
                rooms.stream()
                        .map(ExternalRoomWebhookRequest::toSyncData)
                        .toList()
        );
    }
}
