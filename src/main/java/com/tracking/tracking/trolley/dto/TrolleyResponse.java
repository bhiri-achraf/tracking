package com.tracking.tracking.trolley.dto;

import com.tracking.tracking.trolley.entity.Trolley;

import java.time.Instant;

public record TrolleyResponse(
        Long id,
        String code,
        String name,
        boolean active,
        Instant lastSeenAt,
        Instant createdAt,
        Instant updatedAt
) {
    public static TrolleyResponse from(Trolley trolley) {
        return new TrolleyResponse(
                trolley.getId(),
                trolley.getCode(),
                trolley.getName(),
                trolley.isActive(),
                trolley.getLastSeenAt(),
                trolley.getCreatedAt(),
                trolley.getUpdatedAt()

        );
    }
}
