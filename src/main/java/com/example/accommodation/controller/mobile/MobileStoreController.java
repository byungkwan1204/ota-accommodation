package com.example.accommodation.controller.mobile;

import com.example.accommodation.controller.mobile.request.MobileStoreDetailRequest;
import com.example.accommodation.controller.mobile.request.MobileStoreListRequest;
import com.example.accommodation.controller.mobile.request.MobileStoreRoomListRequest;
import com.example.accommodation.controller.mobile.response.MobileStoreDetailResponse;
import com.example.accommodation.controller.mobile.response.MobileStoreListResponse;
import com.example.accommodation.controller.mobile.response.MobileStoreRoomListResponse;
import com.example.accommodation.global.error.ApiErrorResponse;
import com.example.accommodation.service.mobile.MobileStoreService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Mobile Store", description = "모바일 숙소 조회 API")
@RequiredArgsConstructor
@RequestMapping("/mobile/stores")
public class MobileStoreController {

    private final MobileStoreService mobileStoreService;

    @GetMapping
    @Operation(
            summary = "숙소 목록 조회",
            description = "커서 기반으로 숙소 목록 요약 정보를 조회한다.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "숙소 목록 조회 성공",
                            content = @Content(schema = @Schema(implementation = MobileStoreListResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "잘못된 요청",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    public MobileStoreListResponse getStores(@ModelAttribute @Valid MobileStoreListRequest request) {
        return mobileStoreService.findStores(request);
    }

    @GetMapping("/{storeId}")
    @Operation(
            summary = "숙소 상세 조회",
            description = "숙소 기본 정보와 숙박/대실 최저가를 조회한다.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "숙소 상세 조회 성공",
                            content = @Content(schema = @Schema(implementation = MobileStoreDetailResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "숙소 없음",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    public MobileStoreDetailResponse getStoreDetail(
            @PathVariable @Positive(message = "숙소 ID는 1 이상이어야 합니다.") Long storeId,
            @ParameterObject @ModelAttribute @Valid MobileStoreDetailRequest request
    ) {
        return mobileStoreService.findStoreDetail(storeId, request);
    }

    @GetMapping("/{storeId}/rooms")
    @Operation(
            summary = "숙소 객실 목록 조회",
            description = "숙소에 속한 객실 목록과 객실별 숙박/대실 판매 금액을 조회한다.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "숙소 객실 목록 조회 성공",
                            content = @Content(schema = @Schema(implementation = MobileStoreRoomListResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "숙소 없음",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    public MobileStoreRoomListResponse getStoreRooms(
            @PathVariable @Positive(message = "숙소 ID는 1 이상이어야 합니다.") Long storeId,
            @ParameterObject @ModelAttribute @Valid MobileStoreRoomListRequest request
    ) {
        return mobileStoreService.findStoreRooms(storeId, request);
    }
}
