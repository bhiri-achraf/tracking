package com.tracking.tracking.zone.dto;

import com.tracking.tracking.zone.entity.Zone;

import java.time.Instant;

public record ZoneResponse(
        Long id,
        String name,
        double centerLatitude,
        double centerLongitude,
        int radiusMeters,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
    public static ZoneResponse from(Zone zone) {
        return new ZoneResponse(
                zone.getId(),
                zone.getName(),
                zone.getCenterLatitude(),
                zone.getCenterLongitude(),
                zone.getRadiusMeters(),
                zone.isActive(),
                zone.getCreatedAt(),
                zone.getUpdatedAt()
        );
    }
}
