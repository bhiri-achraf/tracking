package com.tracking.tracking.trolley.dto;

import com.tracking.tracking.trolley.entity.Trolley;
import com.tracking.tracking.trolley.entity.TrolleyPosition;

import java.time.Instant;

public record TrolleyPositionResponse(
        long id,
        long  trolleyId,
        double latitude,
        double longitude,
        Instant recordedAt,
        Instant receivedAt
) {
    public static TrolleyPositionResponse from( TrolleyPosition trolley) {
        return new TrolleyPositionResponse(
                trolley.getId(),
                trolley.getTrolley().getId(),
                trolley.getLatitude(),
                trolley.getLongitude(),
                trolley.getRecordedAt(),
                trolley.getReceivedAt()
        );
    }
}
