package com.tracking.tracking.trolley.component;

import com.tracking.tracking.trolley.repository.TrolleyPositionRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

// Trolleys send positions all day: without this, the table would grow forever.
@Component
@EnableScheduling
@RequiredArgsConstructor
public class PositionCleanup {
    private static final Logger log = LoggerFactory.getLogger(PositionCleanup.class);
    private static final Duration KEEP = Duration.ofDays(7);

    private final TrolleyPositionRepository trolleyPositionRepository;

    // every night at 3:00 (UTC)
    @Scheduled(cron = "0 0 3 * * *", zone = "UTC")
    public void deleteOldPositions() {
        int deleted = trolleyPositionRepository.deleteOlderThan(Instant.now().minus(KEEP));
        log.info("Deleted {} positions older than {} days", deleted, KEEP.toDays());
    }
}
