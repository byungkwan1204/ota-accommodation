package com.example.accommodation.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SaleType {
    STAY("숙박"),
    DAY_USE("대실");

    private final String description;
}
