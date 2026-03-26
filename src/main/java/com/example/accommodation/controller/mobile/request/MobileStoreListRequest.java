package com.example.accommodation.controller.mobile.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@Schema(description = "모바일 숙소 목록 조회 요청")
public record MobileStoreListRequest(

        @Schema(description = "지역", example = "서울")
        String region,

        @Schema(description = "체크인 일자", example = "2026-03-23")
        @NotNull
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate checkIn,

        @Schema(description = "체크아웃 일자", example = "2026-03-24")
        @NotNull(message = "체크아웃 일자는 필수 입력 값 입니다.")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate checkOut,

        @Schema(description = "인원 수", example = "2")
        @NotNull(message = "인원 수는 필수 입력 값 입니다.")
        @Positive(message = "인원 수는 1이상이어야 합니다.")
        Integer guestCount,

        @Schema(description = "다음 조회를 위한 커서", example = "101")
        @Positive(message = "커서는 1 이상이어야 합니다.")
        Long cursor,

        @Schema(description = "조회 건수", example = "20", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull
        @Min(value = 1, message = "조회 건수는 1 이상이어야 합니다.")
        @Max(value = 10, message = "조회 건수는 10 이하여야 합니다.")
        Integer size
) {
}
