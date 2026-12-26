package com.tracking.tracking;

import com.tracking.tracking.trolley.component.PositionCleanup;
import com.tracking.tracking.trolley.dto.TrolleyPositionDto;
import com.tracking.tracking.trolley.dto.TrolleyPositionResponse;
import com.tracking.tracking.trolley.entity.Trolley;
import com.tracking.tracking.trolley.repository.TrolleyRepository;
import com.tracking.tracking.trolley.service.TrolleyPositionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "app.jwt.secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=")
class PositionCleanupTest {

    @Autowired
    PositionCleanup positionCleanup;

    @Autowired
    TrolleyPositionService trolleyPositionService;

    @Autowired
    TrolleyRepository trolleyRepository;

    @Test
    void deletesOldPositionsButKeepsTheNewest() {
        Instant now = Instant.now();
        Instant eightDaysAgo = now.minus(Duration.ofDays(8));
        Instant sixDaysAgo = now.minus(Duration.ofDays(6));

        // 1. a trolley that still moves, and one that has been silent for 8 days
        long moving = createTrolley("TR-700");
        save("TR-700", 35.1, eightDaysAgo);
        save("TR-700", 35.2, sixDaysAgo);
        long silent = createTrolley("TR-701");
        save("TR-701", 35.3, eightDaysAgo.minusSeconds(10));
        save("TR-701", 35.4, eightDaysAgo);

        // 2. the job that runs every night
        positionCleanup.deleteOldPositions();

        // 3. the old positions are gone, but the silent trolley keeps its last one
        assertEquals(List.of(), latitudes(moving, eightDaysAgo));
        assertEquals(List.of(35.2), latitudes(moving, sixDaysAgo));
        assertEquals(List.of(35.4), latitudes(silent, eightDaysAgo));
    }

    private long createTrolley(String code) {
        Trolley trolley = new Trolley();
        trolley.setCode(code);
        trolley.setName("Trolley " + code);
        return trolleyRepository.save(trolley).getId();
    }

    private void save(String code, double latitude, Instant recordedAt) {
        trolleyPositionService.save(code, new TrolleyPositionDto(latitude, 10.6, recordedAt));
    }

    // what is left around this time
    private List<Double> latitudes(long trolleyId, Instant time) {
        return trolleyPositionService.findHistory(trolleyId, time.minusSeconds(60), time.plusSeconds(60)).stream()
                .map(TrolleyPositionResponse::latitude)
                .toList();
    }
}
