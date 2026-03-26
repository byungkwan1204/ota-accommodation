package com.example.accommodation.controller.mobile.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@Schema(description = "모바일 숙소 객실 목록 조회 요청")
public record MobileStoreRoomListRequest(

        @Schema(description = "체크인 일자", example = "2026-03-23")
        @NotNull(message = "체크인 일자는 필수 입력 값 입니다.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate checkIn,

        @Schema(description = "체크아웃 일자", example = "2026-03-24")
        @NotNull(message = "체크아웃 일자는 필수 입력 값 입니다.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate checkOut,

        @Schema(description = "인원 수", example = "2")
        @NotNull(message = "인원 수는 필수 입력 값 입니다.")
        @Positive(message = "인원 수는 1이상이어야 합니다.")
        Integer guestCount
) {
}
