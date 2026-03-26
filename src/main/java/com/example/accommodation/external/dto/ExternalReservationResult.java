package com.example.accommodation.external.dto;

import lombok.Builder;

@Builder
public record ExternalReservationResult(
        String externalReservationId
) {
}
