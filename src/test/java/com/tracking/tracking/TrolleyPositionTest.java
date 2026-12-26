package com.tracking.tracking;

import com.jayway.jsonpath.JsonPath;
import com.tracking.tracking.trolley.dto.TrolleyPositionDto;
import com.tracking.tracking.trolley.service.TrolleyPositionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@SpringBootTest(properties = "app.jwt.secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=")
public class TrolleyPositionTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    TrolleyPositionService trolleyPositionService;

    @Test
    void latestPositionIsTheNewestOne() throws Exception {
        // 1. create a trolley
        String body = mvc.perform(post("/api/trolley")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":"TR-300","name":"Trolley 300"}
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(body, "$.id");

        // 2. save two positions: the older one arrives last
        Instant time = Instant.parse("2026-01-01T10:00:00Z");
        trolleyPositionService.save("TR-300", new TrolleyPositionDto(35.82, 10.64, time.plusSeconds(10)));
        trolleyPositionService.save("TR-300", new TrolleyPositionDto(35.81, 10.63, time));

        // 3. a viewer gets only the newest one
        mvc.perform(get("/api/trolley/positions")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_VIEWER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.trolleyId == " + id + ")].latitude").value(35.82))
                .andExpect(jsonPath("$[?(@.trolleyId == " + id + ")].longitude").value(10.64));
        // 4. now Redis has a copy: a newer position changes it, a late one does not
        trolleyPositionService.save("TR-300", new TrolleyPositionDto(35.84, 10.66, time.plusSeconds(30)));
        trolleyPositionService.save("TR-300", new TrolleyPositionDto(35.83, 10.65, time.plusSeconds(20)));
        mvc.perform(get("/api/trolley/positions")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_VIEWER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.trolleyId == " + id + ")].latitude").value(35.84));
    }
    @Test
    void historyIsTheRouteBetweenTwoTimes() throws Exception {
        // 1. create a trolley
        String body = mvc.perform(post("/api/trolley")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"code":"TR-301","name":"Trolley 301"}
                            """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(body, "$.id");

        // 2. save three positions in the wrong order: the last one is two hours later
        Instant time = Instant.parse("2026-01-01T10:00:00Z");
        trolleyPositionService.save("TR-301", new TrolleyPositionDto(35.82, 10.64, time.plusSeconds(10)));
        trolleyPositionService.save("TR-301", new TrolleyPositionDto(35.81, 10.63, time));
        trolleyPositionService.save("TR-301", new TrolleyPositionDto(35.83, 10.65, time.plusSeconds(7200)));

        // 3. a viewer asks for one hour: two positions, the oldest first
        mvc.perform(get("/api/trolley/" + id + "/positions")
                        .param("from", "2026-01-01T10:00:00Z")
                        .param("to", "2026-01-01T11:00:00Z")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_VIEWER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].latitude").value(35.81))
                .andExpect(jsonPath("$[1].latitude").value(35.82));

        // 4. more than 24 hours is refused
        mvc.perform(get("/api/trolley/" + id + "/positions")
                        .param("from", "2026-01-01T10:00:00Z")
                        .param("to", "2026-01-03T10:00:00Z")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_VIEWER"))))
                .andExpect(status().isBadRequest());
    }

}
