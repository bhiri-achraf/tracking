package com.tracking.tracking.simulator;

import com.hivemq.client.mqtt.mqtt5.Mqtt5Client;
import com.tracking.tracking.trolley.dto.TrolleyPositionDto;
import com.tracking.tracking.trolley.entity.Trolley;
import com.tracking.tracking.trolley.repository.TrolleyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.integration.mqtt.client.core.Mqtt5ClientManager;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Component
@EnableScheduling
@ConditionalOnBooleanProperty("app.simulator.enabled")
@RequiredArgsConstructor
public class TrolleySimulator {
    private static final double START_LATITUDE = 35.8256;
    private static final double START_LONGITUDE = 10.6370;
    private static final double MAX_DISTANCE_METERS = 300;
    private static final double STEP_METERS = 10;
    private static final double METERS_PER_DEGREE = 111_320;

    private record Place(double north,double east, double direction){}
    private final TrolleyRepository trolleyRepository;
    private final Mqtt5ClientManager mqttClient;
    private final JsonMapper jsonMapper;
    private final Map<Long, Place> places = new HashMap<>();

    @Scheduled(fixedRate = 3000)
    public void moveAll() {
        for (Trolley trolley : trolleyRepository.findByActiveTrue()) {
            Place place = move(places.getOrDefault(trolley.getId(), randomStart()));
            places.put(trolley.getId(), place);
            send(trolley.getCode(), place);
        }
    }

    private Place randomStart() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        return new Place(random.nextDouble(-200, 200), random.nextDouble(-200, 200),
                random.nextDouble(2 * Math.PI));
    }

    private Place move(Place place) {
        // turn a little, left or right
        double direction = place.direction() + ThreadLocalRandom.current().nextDouble(-0.4, 0.4);
        // too far: turn back to the start
        if (Math.hypot(place.north(), place.east()) > MAX_DISTANCE_METERS) {
            direction = Math.atan2(-place.east(), -place.north());
        }
        return new Place(
                place.north() + STEP_METERS * Math.cos(direction),
                place.east() + STEP_METERS * Math.sin(direction),
                direction);
    }

    private void send(String code, Place place) {
        double latitude = START_LATITUDE + place.north() / METERS_PER_DEGREE;
        double longitude = START_LONGITUDE
                + place.east() / (METERS_PER_DEGREE * Math.cos(Math.toRadians(START_LATITUDE)));

        Mqtt5Client client = mqttClient.getClient();
        client.toAsync().publishWith()
                .topic("trolley/" + code + "/position")
                .payload(jsonMapper.writeValueAsBytes(new TrolleyPositionDto(latitude, longitude, Instant.now())))
                .send();
    }

}
