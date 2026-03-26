package com.example.accommodation.controller.external.request;

import com.example.accommodation.domain.SaleType;
import com.example.accommodation.external.dto.ExternalRatePlanSyncData;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "외부 요금 정책 웹훅 요청")
public record ExternalRatePlanWebhookRequest(
        @Schema(description = "판매 유형", implementation = SaleType.class)
        @NotNull(message = "판매 유형은 필수 입력 값 입니다.")
        SaleType saleType,

        @Schema(description = "판매 가능 여부", example = "true")
        boolean isSellable,

        @ArraySchema(schema = @Schema(implementation = ExternalInventoryWebhookRequest.class))
        @NotEmpty(message = "인벤토리 목록은 1개 이상이어야 합니다.")
        List<@Valid ExternalInventoryWebhookRequest> inventories
) {
    public ExternalRatePlanSyncData toSyncData() {
        return new ExternalRatePlanSyncData(
                saleType,
                isSellable,
                inventories.stream()
                        .map(ExternalInventoryWebhookRequest::toSyncData)
                        .toList()
        );
    }
}
