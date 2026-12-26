package com.tracking.tracking.alert.dto;

import com.tracking.tracking.alert.entity.Alert;

import java.time.Instant;

public record AlertResponse(
        long id,
        long trolleyId,
        String trolleyCode,
        String trolleyName,
        double latitude,
        double longitude,
        Instant leftAt,
        Instant returnedAt
) {
    public static AlertResponse from(Alert alert) {
        return new AlertResponse(
                alert.getId(),
                alert.getTrolley().getId(),
                alert.getTrolley().getCode(),
                alert.getTrolley().getName(),
                alert.getLatitude(),
                alert.getLongitude(),
                alert.getLeftAt(),
                alert.getReturnedAt()
        );
    }
}
