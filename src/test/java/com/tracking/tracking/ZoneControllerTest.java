package com.tracking.tracking;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@SpringBootTest(properties = "app.jwt.secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=")
class ZoneControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void adminCanDeactivateZone() throws Exception {
        // 1. create a zone: it starts active
        mvc.perform(post("/api/zone")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Parking","centerLatitude":35.8,"centerLongitude":10.6,"radiusMeters":200}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.active").value(true));

        // 2. deactivate it
        mvc.perform(put("/api/zone/{id}", 1)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Parking","centerLatitude":35.8,"centerLongitude":10.6,"radiusMeters":200,"active":false}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        // TODO 1: copy the block above, but send a PUT to /api/zone/1
        //         and add "active":false to the JSON
        // TODO 2: expect isOk(), and $.active to be false
    }


}