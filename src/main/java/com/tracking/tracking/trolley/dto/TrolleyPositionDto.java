package com.tracking.tracking.trolley.dto;

import jakarta.validation.constraints.NotNull;
import org.hibernate.validator.constraints.Range;

import java.time.Instant;

public record TrolleyPositionDto(
        @NotNull @Range(min = -90, max = 90) Double latitude,
        @NotNull @Range(min = -180, max = 180) Double longitude,
        @NotNull Instant recordedAt
) {
}
