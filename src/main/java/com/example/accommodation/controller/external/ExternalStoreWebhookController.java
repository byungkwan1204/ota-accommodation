package com.example.accommodation.controller.external;

import com.example.accommodation.controller.external.request.ExternalStoreWebhookRequest;
import com.example.accommodation.controller.external.response.ExternalStoreWebhookResponse;
import com.example.accommodation.global.error.ApiErrorResponse;
import com.example.accommodation.service.external.ExternalStoreSyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "External Store Webhook", description = "외부 숙소 웹훅 API")
@RequiredArgsConstructor
@RequestMapping("/external/webhooks/stores")
public class ExternalStoreWebhookController {

    private final ExternalStoreSyncService externalStoreSyncService;

    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "외부 숙소 웹훅 수신",
            description = "외부 OTA의 숙소 변경 웹훅을 수신하여 내부 DB에 동기화한다.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "동기화 성공",
                            content = @Content(schema = @Schema(implementation = ExternalStoreWebhookResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "잘못된 요청",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    public ExternalStoreWebhookResponse syncStore(
            @RequestBody @Valid ExternalStoreWebhookRequest request
    ) {
        return externalStoreSyncService.syncStore(request);
    }
}
