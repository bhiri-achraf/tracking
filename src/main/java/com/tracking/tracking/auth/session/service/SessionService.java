package com.tracking.tracking.auth.session.service;

import com.tracking.tracking.auth.session.dto.SessionResponse;
import com.tracking.tracking.auth.session.entity.SessionEntity;
import com.tracking.tracking.auth.session.repository.SessionRepository;
import com.tracking.tracking.common.exception.NotFoundException;
import com.tracking.tracking.common.exception.UnauthorizedException;
import com.tracking.tracking.user.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)

public class SessionService {

    // what renew() gives back: the user, and their new refresh token
    public record Renewed(User user, String refreshToken) {
    }

    private final SessionRepository sessionRepository;
    private final Duration lifetime;
    private final SecureRandom random = new SecureRandom();

    public SessionService(SessionRepository sessionRepository,
                          @Value("${app.refresh-token-days}") long days) {
        this.sessionRepository = sessionRepository;
        this.lifetime = Duration.ofDays(days);
    }

    // login
    @Transactional
    public String open(User user, String userAgent, String ip) {
        String token = newToken();
        SessionEntity session = new SessionEntity();
        session.setUser(user);
        session.setRefreshTokenHash(hash(token));
        session.setUserAgent(shorten(userAgent));
        session.setIp(ip);
        session.setExpiresAt(Instant.now().plus(lifetime));
        sessionRepository.save(session);
        return token;
    }

    // refresh: the old token stops working, a new one replaces it
    @Transactional
    public Renewed renew(String token) {
        SessionEntity session = sessionRepository.findAndLockByHash(hash(token))
                .filter(s -> s.getRevokedAt() == null)
                .filter(s -> s.getExpiresAt().isAfter(Instant.now()))
                .filter(s -> s.getUser().isActive())
                .orElseThrow(() -> new UnauthorizedException("Please log in again"));
        String newToken = newToken();
        session.setRefreshTokenHash(hash(newToken));
        session.setExpiresAt(Instant.now().plus(lifetime));
        return new Renewed(session.getUser(), newToken);
    }

    // logout
    @Transactional
    public void close(String token) {
        sessionRepository.findAndLockByHash(hash(token)).ifPresent(this::revoke);
    }

    // "my devices"
    public List<SessionResponse> findActive(Long userId) {
        return sessionRepository
                .findByUserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByIdDesc(userId, Instant.now())
                .stream().map(SessionResponse::from).toList();
    }

    @Transactional
    public void closeOne(Long userId, Long id) {
        revoke(sessionRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new NotFoundException("Session not found: " + id)));
    }

    private void revoke(SessionEntity session) {
        if (session.getRevokedAt() == null) {
            session.setRevokedAt(Instant.now());
        }
    }

    private String newToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String token) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private String shorten(String userAgent) {
        return userAgent == null || userAgent.length() <= 500 ? userAgent : userAgent.substring(0, 500);
    }
}
