package com.example.accommodation.controller.mobile.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

@Schema(description = "모바일 예약 생성 요청")
public record MobileReservationCreateRequest(

        @Schema(description = "요금제 ID", example = "2001")
        @NotNull(message = "요금제 ID는 필수 입력 값 입니다.")
        @Positive(message = "요금제 ID는 1 이상이어야 합니다.")
        Long ratePlanId,

        @Schema(description = "체크인 일자", example = "2026-03-23")
        @NotNull(message = "체크인 일자는 필수 입력 값 입니다.")
        LocalDate checkIn,

        @Schema(description = "체크아웃 일자", example = "2026-03-24")
        @NotNull(message = "체크아웃 일자는 필수 입력 값 입니다.")
        LocalDate checkOut,

        @Schema(description = "인원 수", example = "2")
        @NotNull(message = "인원 수는 필수 입력 값 입니다.")
        @Positive(message = "인원 수는 1이상이어야 합니다.")
        Integer guestCount,

        @Schema(description = "예약자명", example = "홍길동")
        @NotBlank(message = "예약자명은 필수 입력 값 입니다.")
        String reserverName,

        @Schema(description = "예약자 연락처", example = "01012345678")
        @NotBlank(message = "예약자 연락처는 필수 입력 값 입니다.")
        String reserverPhone
) {
}
