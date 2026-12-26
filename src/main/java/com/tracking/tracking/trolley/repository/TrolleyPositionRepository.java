package com.tracking.tracking.trolley.repository;

import com.tracking.tracking.trolley.entity.TrolleyPosition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

public interface TrolleyPositionRepository extends JpaRepository<TrolleyPosition, Long> {

    // for each trolley, only its newest position
    @Query(value = """
            SELECT newest.*
            FROM trolley t
            CROSS JOIN LATERAL (
                SELECT *
                FROM trolley_position p
                WHERE p.trolley_id = t.id
                ORDER BY p.recorded_at DESC, p.id DESC
                LIMIT 1
            ) newest
            """, nativeQuery = true)
    List<TrolleyPosition> findLatest();
    boolean existsByTrolleyIdAndRecordedAtAfter(Long trolleyId, Instant recordedAt);
    // the route of one trolley, the oldest position first
    List<TrolleyPosition> findByTrolleyIdAndRecordedAtBetweenOrderByRecordedAtAscIdAsc(Long trolleyId, Instant from, Instant to);
}
