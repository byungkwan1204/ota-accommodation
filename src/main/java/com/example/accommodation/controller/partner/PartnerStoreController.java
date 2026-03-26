package com.example.accommodation.controller.partner;

import com.example.accommodation.controller.partner.request.PartnerInventoryCreateRequest;
import com.example.accommodation.controller.partner.request.PartnerRatePlanCreateRequest;
import com.example.accommodation.controller.partner.request.PartnerRoomCreateRequest;
import com.example.accommodation.controller.partner.request.PartnerStoreCreateRequest;
import com.example.accommodation.controller.partner.response.PartnerInventoryCreateResponse;
import com.example.accommodation.controller.partner.response.PartnerRatePlanCreateResponse;
import com.example.accommodation.controller.partner.response.PartnerRoomCreateResponse;
import com.example.accommodation.controller.partner.response.PartnerStoreCreateResponse;
import com.example.accommodation.global.error.ApiErrorResponse;
import com.example.accommodation.service.partner.PartnerStoreService;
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
@Tag(name = "Partner Store", description = "파트너 숙소 등록 API")
@RequiredArgsConstructor
@RequestMapping("/partner")
public class PartnerStoreController {

    private final PartnerStoreService partnerStoreService;

    @PostMapping("/stores")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "숙소 등록",
            description = "파트너가 숙소를 등록한다.",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "숙소 등록 성공",
                            content = @Content(schema = @Schema(implementation = PartnerStoreCreateResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "잘못된 요청",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    public PartnerStoreCreateResponse createStore(@RequestBody @Valid PartnerStoreCreateRequest request) {
        return partnerStoreService.createStore(request);
    }

    @PostMapping("/rooms")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "객실 등록",
            description = "파트너가 객실을 등록한다.",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "객실 등록 성공",
                            content = @Content(schema = @Schema(implementation = PartnerRoomCreateResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "숙소 없음",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    public PartnerRoomCreateResponse createRoom(@RequestBody @Valid PartnerRoomCreateRequest request) {
        return partnerStoreService.createRoom(request);
    }

    @PostMapping("/rateplans")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "요금 정책 등록",
            description = "파트너가 객실의 요금 정책을 등록한다.",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "요금 정책 등록 성공",
                            content = @Content(schema = @Schema(implementation = PartnerRatePlanCreateResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "객실 없음",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    public PartnerRatePlanCreateResponse createRatePlan(@RequestBody @Valid PartnerRatePlanCreateRequest request) {
        return partnerStoreService.createRatePlan(request);
    }

    @PostMapping("/inventories")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "날짜별 재고 등록",
            description = "파트너가 날짜별 판매 재고를 등록한다.",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "재고 등록 성공",
                            content = @Content(schema = @Schema(implementation = PartnerInventoryCreateResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "잘못된 요청",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "요금 정책 없음",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    public PartnerInventoryCreateResponse createInventory(@RequestBody @Valid PartnerInventoryCreateRequest request) {
        return partnerStoreService.createInventory(request);
    }
}
