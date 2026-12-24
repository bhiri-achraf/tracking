package com.tracking.tracking.user.dto;

import com.tracking.tracking.user.entity.User;
import com.tracking.tracking.user.enums.UserType;

import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        boolean active,
        UserType role,
        Instant lastLoginAt,
        Instant createdAt,
        Instant updatedAt

) {
    public static UserResponse from(User user){
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.isActive(),
                user.getRole(),
                user.getLastLoginAt(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
