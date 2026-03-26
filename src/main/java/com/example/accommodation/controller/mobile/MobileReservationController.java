package com.example.accommodation.controller.mobile;

import com.example.accommodation.controller.mobile.request.MobileReservationCancelRequest;
import com.example.accommodation.controller.mobile.request.MobileReservationConfirmRequest;
import com.example.accommodation.controller.mobile.request.MobileReservationCreateRequest;
import com.example.accommodation.controller.mobile.response.MobileReservationCancelResponse;
import com.example.accommodation.controller.mobile.response.MobileReservationConfirmResponse;
import com.example.accommodation.controller.mobile.response.MobileReservationCreateResponse;
import com.example.accommodation.global.error.ApiErrorResponse;
import com.example.accommodation.service.mobile.MobileReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Mobile Reservation", description = "모바일 예약 API")
@RequiredArgsConstructor
@RequestMapping("/mobile/reservations")
public class MobileReservationController {

    private final MobileReservationService mobileReservationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "예약 생성",
            description = "모바일 예약을 생성하고 재고를 차감한다.",
            responses = {
                    @ApiResponse(
                            responseCode = "201",
                            description = "예약 생성 성공",
                            content = @Content(schema = @Schema(implementation = MobileReservationCreateResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "잘못된 요청",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    public MobileReservationCreateResponse createReservation(
            @RequestBody @Valid MobileReservationCreateRequest request
    ) {
        return mobileReservationService.createReservation(request);
    }

    @PostMapping("/confirm")
    @Operation(
            summary = "예약 확정",
            description = "예약 상태를 확정으로 변경한다.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "예약 확정 성공",
                            content = @Content(schema = @Schema(implementation = MobileReservationConfirmResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "예약 없음",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    public MobileReservationConfirmResponse confirmReservation(
            @RequestBody @Valid MobileReservationConfirmRequest request
    ) {
        return mobileReservationService.confirmReservation(request);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "예약 취소",
            description = "예약을 취소하고 재고를 복구한다.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "예약 취소 성공",
                            content = @Content(schema = @Schema(implementation = MobileReservationCancelResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "예약 없음",
                            content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
                    )
            }
    )
    public MobileReservationCancelResponse cancelReservation(
            @PathVariable @Positive(message = "예약 ID는 1 이상이어야 합니다.") Long id,
            @RequestBody(required = false) MobileReservationCancelRequest request
    ) {
        return mobileReservationService.cancelReservation(id, request);
    }
}
