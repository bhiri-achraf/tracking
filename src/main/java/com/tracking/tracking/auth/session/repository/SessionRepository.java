package com.tracking.tracking.auth.session.repository;

import com.tracking.tracking.auth.session.entity.SessionEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface SessionRepository extends JpaRepository<SessionEntity,Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SessionEntity s where s.refreshTokenHash = :hash")
    Optional<SessionEntity> findAndLockByHash(String hash);

    List<SessionEntity> findByUserIdAndRevokedAtIsNullAndExpiresAtAfterOrderByIdDesc(long userId, Instant now);

    Optional<SessionEntity> findByIdAndUserId(long id, long userId);
}
