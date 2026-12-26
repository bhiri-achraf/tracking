package com.tracking.tracking;

import com.tracking.tracking.alert.entity.Alert;
import com.tracking.tracking.alert.repository.AlertRepository;
import com.tracking.tracking.alert.service.AlertService;
import com.tracking.tracking.trolley.dto.SetZonesRequest;
import com.tracking.tracking.trolley.dto.TrolleyPositionDto;
import com.tracking.tracking.trolley.entity.Trolley;
import com.tracking.tracking.trolley.repository.TrolleyRepository;
import com.tracking.tracking.trolley.service.TrolleyService;
import com.tracking.tracking.zone.entity.Zone;
import com.tracking.tracking.zone.repository.ZoneRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.time.Instant;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@SpringBootTest(properties = "app.jwt.secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=")
class AlertServiceTest {
    @Autowired
    MockMvc mvc;

    @Autowired
    AlertService alertService;

    @Autowired
    AlertRepository alertRepository;

    @Autowired
    TrolleyService trolleyService;

    @Autowired
    TrolleyRepository trolleyRepository;

    @Autowired
    ZoneRepository zoneRepository;

    @Test
    void alertOpensWhenTrolleyLeavesAndClosesWhenItReturns() throws Exception {
        // 1. a trolley that must stay within 200 meters of a point
        Trolley trolley = new Trolley();
        trolley.setCode("TR-500");
        trolley.setName("Trolley 500");
        Long trolleyId = trolleyRepository.save(trolley).getId();

        Zone zone = new Zone();
        zone.setName("alert test zone");
        zone.setCenterLatitude(35.0);
        zone.setCenterLongitude(10.0);
        zone.setRadiusMeters(200);
        zoneRepository.save(zone);
        trolleyService.setZones(trolleyId, new SetZonesRequest(Set.of(zone.getId())));

        Instant time = Instant.parse("2026-01-01T10:00:00Z");

        // 2. inside: no alert
        alertService.check("TR-500", new TrolleyPositionDto(35.001, 10.0, time));
        assertThat(alertRepository.findByTrolleyIdAndReturnedAtIsNull(trolleyId)).isEmpty();

        // 3. outside two times: only one alert, with the time of the first
        alertService.check("TR-500", new TrolleyPositionDto(35.003, 10.0, time.plusSeconds(10)));
        alertService.check("TR-500", new TrolleyPositionDto(35.004, 10.0, time.plusSeconds(20)));
        Alert open = alertRepository.findByTrolleyIdAndReturnedAtIsNull(trolleyId).orElseThrow();
        assertThat(open.getLeftAt()).isEqualTo(time.plusSeconds(10));
// a viewer sees it in the open alerts
        mvc.perform(get("/api/alert?open=true")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_VIEWER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].trolleyCode").value("TR-500"));
        // 4. back inside: the same alert is closed
        alertService.check("TR-500", new TrolleyPositionDto(35.0, 10.0, time.plusSeconds(30)));
        Alert closed = alertRepository.findById(open.getId()).orElseThrow();
        assertThat(closed.getReturnedAt()).isEqualTo(time.plusSeconds(30));
    }
}