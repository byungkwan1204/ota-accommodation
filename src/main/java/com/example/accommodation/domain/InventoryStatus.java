package com.example.accommodation.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum InventoryStatus {
    STABLE("정상"),
    DELETED("삭제"),
    CLOSED("마감");

    private final String description;
}
