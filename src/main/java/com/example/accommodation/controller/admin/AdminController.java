package com.example.accommodation.controller.admin;

import com.example.accommodation.controller.admin.request.AdminReservationDetailRequest;
import com.example.accommodation.controller.admin.request.AdminReservationListRequest;
import com.example.accommodation.controller.admin.request.AdminStoreDetailRequest;
import com.example.accommodation.controller.admin.request.AdminStoreListRequest;
import com.example.accommodation.controller.admin.response.AdminReservationDetailResponse;
import com.example.accommodation.controller.admin.response.AdminReservationListResponse;
import com.example.accommodation.controller.admin.response.AdminStoreDetailResponse;
import com.example.accommodation.controller.admin.response.AdminStoreListResponse;
import com.example.accommodation.global.error.ApiErrorResponse;
import com.example.accommodation.service.admin.AdminService;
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
@Tag(name = "Admin", description = "관리자 운영 API")
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/stores")
    @Operation(
            summary = "관리자 숙소 목록 조회",
            description = "관리자가 전체 숙소 목록을 조회한다.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "숙소 목록 조회 성공",
                            content = @Content(schema = @Schema(implementation = AdminStoreListResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "잘못된 요청",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    public AdminStoreListResponse getStores(@ParameterObject @ModelAttribute @Valid AdminStoreListRequest request) {
        return adminService.findStores(request);
    }

    @GetMapping("/stores/{storeId}")
    @Operation(
            summary = "관리자 숙소 상세 조회",
            description = "관리자가 숙소 단건 정보를 조회한다.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "숙소 상세 조회 성공",
                            content = @Content(schema = @Schema(implementation = AdminStoreDetailResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "숙소 없음",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    public AdminStoreDetailResponse getStore(
            @PathVariable @Positive(message = "숙소 ID는 1 이상이어야 합니다.") Long storeId
    ) {
        return adminService.findStore(new AdminStoreDetailRequest(storeId));
    }

    @GetMapping("/reservations")
    @Operation(
            summary = "관리자 예약 목록 조회",
            description = "관리자가 전체 예약 목록을 조회한다.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "예약 목록 조회 성공",
                            content = @Content(schema = @Schema(implementation = AdminReservationListResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "잘못된 요청",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    public AdminReservationListResponse getReservations(
            @ParameterObject @ModelAttribute @Valid AdminReservationListRequest request
    ) {
        return adminService.findReservations(request);
    }

    @GetMapping("/reservations/{reservationId}")
    @Operation(
            summary = "관리자 예약 상세 조회",
            description = "관리자가 예약 단건 정보를 조회한다.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "예약 상세 조회 성공",
                            content = @Content(schema = @Schema(implementation = AdminReservationDetailResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "예약 없음",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    public AdminReservationDetailResponse getReservation(
            @PathVariable @Positive(message = "예약 ID는 1 이상이어야 합니다.") Long reservationId
    ) {
        return adminService.findReservation(new AdminReservationDetailRequest(reservationId));
    }
}
