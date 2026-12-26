package com.tracking.tracking.trolley.component;

import com.tracking.tracking.trolley.dto.TrolleyPositionResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.List;

// The latest position of each trolley, in Redis: one hash, trolley id -> position as JSON.
// It is only a copy: when Redis is empty or down, PostgreSQL has the answer.
@Component
@RequiredArgsConstructor
public class LatestPositionStore {
    private static final Logger log = LoggerFactory.getLogger(LatestPositionStore.class);
    private static final String KEY = "latest-positions";
    // after one minute Redis forgets the copy, and we take a new one from PostgreSQL
    private static final Duration MAX_AGE = Duration.ofMinutes(1);

    private final StringRedisTemplate redis;
    private final JsonMapper jsonMapper;

    // empty = no copy in Redis now
    public List<TrolleyPositionResponse> findAll() {
        try {
            return redis.<String, String>opsForHash().values(KEY).stream()
                    .map(this::read)
                    .toList();
        } catch (DataAccessException e) {
            log.warn("Redis does not answer: {}", e.getMessage());
            return List.of();
        }
    }

    // a new copy, from PostgreSQL
    public void fill(List<TrolleyPositionResponse> positions) {
        try {
            positions.forEach(this::put);
            redis.expire(KEY, MAX_AGE);
        } catch (DataAccessException e) {
            log.warn("Redis does not answer: {}", e.getMessage());
        }
    }

    // one new position
    public void update(TrolleyPositionResponse position) {
        try {
            String current = redis.<String, String>opsForHash().get(KEY, String.valueOf(position.trolleyId()));
            if (current != null && read(current).recordedAt().isAfter(position.recordedAt())) {
                return; // a late message: Redis already has a newer position
            }
            put(position);
            // no expiry = there was no full copy: remove it, the next read makes one
            if (redis.getExpire(KEY) < 0) {
                redis.delete(KEY);
            }
        } catch (DataAccessException e) {
            log.warn("Redis does not answer: {}", e.getMessage());
        }
    }

    private void put(TrolleyPositionResponse position) {
        redis.opsForHash().put(KEY, String.valueOf(position.trolleyId()), jsonMapper.writeValueAsString(position));
    }

    private TrolleyPositionResponse read(String json) {
        return jsonMapper.readValue(json, TrolleyPositionResponse.class);
    }
}