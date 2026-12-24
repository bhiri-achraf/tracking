package com.tracking.tracking.auth.session.dto;

import com.tracking.tracking.auth.session.entity.SessionEntity;

import java.time.Instant;

public record SessionResponse(
        Long id,
        String userAgent,
        String ip,
        Instant createdAt,
        Instant updatedAt
) {
    public static SessionResponse from(SessionEntity session) {
        return new SessionResponse(
                session.getId(),
                session.getUserAgent(),
                session.getIp(),
                session.getCreatedAt(),
                session.getUpdatedAt()
        );
    }
}
