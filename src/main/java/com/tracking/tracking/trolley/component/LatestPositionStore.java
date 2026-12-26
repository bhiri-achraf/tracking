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

    // empty = no full copy in Redis now
    public List<TrolleyPositionResponse> findAll() {
        try {
            List<String> values = redis.<String, String>opsForHash().values(KEY);
            // no expiry = only the trolleys that moved since the last copy, not all of them
            if (redis.getExpire(KEY) < 0) {
                return List.of();
            }
            return values.stream().map(this::read).toList();
        } catch (DataAccessException e) {
            log.warn("Redis does not answer: {}", e.getMessage());
            return List.of();
        }
    }

    // all the positions, from PostgreSQL: now the copy is full, and it gets an expiry
    public void fill(List<TrolleyPositionResponse> positions) {
        try {
            // IfAbsent: what is already there was just sent by the trolley, so it is newer
            positions.forEach(position -> redis.opsForHash().putIfAbsent(KEY, id(position), write(position)));
            redis.expire(KEY, MAX_AGE);
        } catch (DataAccessException e) {
            log.warn("Redis does not answer: {}", e.getMessage());
        }
    }

    // the newest position of one trolley
    public void update(TrolleyPositionResponse position) {
        try {
            redis.opsForHash().put(KEY, id(position), write(position));
        } catch (DataAccessException e) {
            log.warn("Redis does not answer: {}", e.getMessage());
        }
    }

    private String id(TrolleyPositionResponse position) {
        return String.valueOf(position.trolleyId());
    }

    private String write(TrolleyPositionResponse position) {
        return jsonMapper.writeValueAsString(position);
    }

    private TrolleyPositionResponse read(String json) {
        return jsonMapper.readValue(json, TrolleyPositionResponse.class);
    }
}