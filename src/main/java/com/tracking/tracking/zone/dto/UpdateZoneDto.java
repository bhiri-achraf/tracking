package com.tracking.tracking.zone.dto;

import jakarta.validation.constraints.*;
import org.hibernate.validator.constraints.Range;

public record UpdateZoneDto(
        @NotBlank @Size(max = 150) String name,
        @NotNull @Range(min = -90, max = 90) double centerLatitude,
        @NotNull @Range(min = -180, max = 180) double centerLongitude,
        @NotNull @Positive int radiusMeters,
        boolean active
) {
}
