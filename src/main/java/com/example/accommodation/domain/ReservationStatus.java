package com.example.accommodation.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ReservationStatus {
    PREPARED("예약 준비"),
    CONFIRMED("예약 확정"),
    CANCELED("예약 취소");

    private final String description;
}
