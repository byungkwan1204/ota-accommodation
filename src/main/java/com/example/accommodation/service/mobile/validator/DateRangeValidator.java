package com.example.accommodation.service.mobile.validator;

import com.example.accommodation.global.error.BadRequestException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;

@Component
public class DateRangeValidator {

    /**
     * <h4> 날짜 범위를 검증한다 </h4>
     * @param checkIn 체크인 일자
     * @param checkOut 체크아웃 일자
     */
    public void validate(LocalDate checkIn, LocalDate checkOut) {

        if (checkIn == null || checkOut == null) {
            throw new BadRequestException(
                    "체크인/체크아웃 일자는 필수입니다.",
                    new IllegalArgumentException("checkIn 또는 checkOut 이 null 입니다.")
            );
        }

        if (!checkIn.isBefore(checkOut)) {
            throw new BadRequestException(
                    "체크인 일자는 체크아웃 일자보다 이전이어야 합니다.",
                    new IllegalArgumentException("checkIn=" + checkIn + ", checkOut=" + checkOut)
            );
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);

        if (nights <= 0) {
            throw new BadRequestException(
                    "숙박 일수는 1박 이상이어야 합니다.",
                    new IllegalArgumentException("nights=" + nights)
            );
        }
    }
}
