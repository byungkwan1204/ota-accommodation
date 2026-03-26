package com.example.accommodation.controller.external.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

@Schema(description = "외부 숙소 웹훅 응답")
@Builder
public record ExternalStoreWebhookResponse(
        @Schema(description = "외부 숙소 ID", example = "EXT-STORE-1001")
        String externalId,

        @Schema(description = "처리 결과", example = "SUCCESS")
        String result,

        @Schema(description = "메시지", example = "외부 숙소 동기화가 완료되었습니다.")
        String message
) {
    public static ExternalStoreWebhookResponse success(String externalId) {
        return ExternalStoreWebhookResponse.builder()
                .externalId(externalId)
                .result("SUCCESS")
                .message("외부 숙소 동기화가 완료되었습니다.")
                .build();
    }
}
