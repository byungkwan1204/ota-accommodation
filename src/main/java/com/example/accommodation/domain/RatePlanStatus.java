package com.example.accommodation.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RatePlanStatus {
    STABLE("정상"),
    DELETED("삭제");

    private final String description;
}
