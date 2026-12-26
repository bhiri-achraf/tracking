package com.tracking.tracking.trolley.repository;

import com.tracking.tracking.trolley.entity.TrolleyPosition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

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

    // the newest position of each trolley always stays: the map shows it
    @Transactional
    @Modifying
    @Query(value = """
            DELETE FROM trolley_position p
            WHERE p.recorded_at < :limit
              AND p.id NOT IN (
                SELECT newest.id
                FROM trolley t
                CROSS JOIN LATERAL (
                    SELECT id
                    FROM trolley_position
                    WHERE trolley_id = t.id
                    ORDER BY recorded_at DESC, id DESC
                    LIMIT 1
                ) newest
              )
            """, nativeQuery = true)
    int deleteOlderThan(Instant limit);
}
