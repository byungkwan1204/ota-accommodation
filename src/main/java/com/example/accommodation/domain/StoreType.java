package com.example.accommodation.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StoreType {
    INTERNAL("직접 등록"),
    EXTERNAL("외부 연동");

    private final String description;
}
