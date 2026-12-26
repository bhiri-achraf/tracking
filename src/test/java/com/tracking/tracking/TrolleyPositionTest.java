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
    }

}
