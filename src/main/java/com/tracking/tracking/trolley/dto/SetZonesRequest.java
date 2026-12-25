package com.tracking.tracking.trolley.dto;

import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record SetZonesRequest(
        @NotNull Set<@NotNull Long> zoneIds
) {
}