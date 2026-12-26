package com.tracking.tracking;

import com.tracking.tracking.mqtt.component.PositionListener;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;

import static org.awaitility.Awaitility.await;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@SpringBootTest(properties = "app.jwt.secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=")
class PositionKafkaTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    PositionListener positionListener;

    @Test
    void positionIsSavedThroughKafka() throws Exception {
        // 1. create a trolley
        mvc.perform(post("/api/trolley")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":"TR-400","name":"Trolley 400"}
                                """))
                .andExpect(status().isCreated());

        String json = """
                {"latitude":35.84,"longitude":10.62,"recordedAt":"2026-01-01T10:00:00Z"}
                """;
        // 2. an unknown trolley: it must not block the next message
        positionListener.receive("trolley/UNKNOWN/position", json);
        // 3. a good position
        positionListener.receive("trolley/TR-400/position", json);

        // 4. Kafka needs a moment: ask again until the position is there
        await().atMost(Duration.ofSeconds(20)).untilAsserted(() ->
                mvc.perform(get("/api/trolley/positions")
                                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_VIEWER"))))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$[?(@.latitude == 35.84)].longitude").value(10.62)));
    }
}