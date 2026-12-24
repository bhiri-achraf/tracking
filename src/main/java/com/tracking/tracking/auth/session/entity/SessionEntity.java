package com.tracking.tracking.auth.session.entity;


import com.tracking.tracking.common.entity.BaseEntity;
import com.tracking.tracking.user.entity.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "session")
@Getter
@Setter
@NoArgsConstructor
public class SessionEntity extends BaseEntity {


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false, unique = true)
    private String refreshTokenHash;

    private String userAgent;

    private String ip;

    @Column(nullable = false)
    private Instant expiresAt;

    private Instant revokedAt;
}
