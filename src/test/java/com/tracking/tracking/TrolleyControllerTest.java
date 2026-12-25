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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@SpringBootTest(properties = "app.jwt.secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=")
class TrolleyControllerTest {

    @Autowired
    MockMvc mvc;

    @Test
    void viewerCannotCreateTrolley() throws Exception {
        mvc.perform(post("/api/trolley")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_VIEWER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":"TR-100","name":"Trolley 100"}
                                """))
                .andExpect(status().isForbidden());
    }
    @Test
    void adminCanCreateTrolley() throws Exception {
        mvc.perform(post("/api/trolley")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"code":"TR-101","name":"Trolley 101"}
                        """)
        ).andExpect(status().isCreated());
    }
    @Test
    void duplicateCodeReturnsConflict() throws Exception {
        // first time: the code is free
        mvc.perform(post("/api/trolley")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"code":"TR-102","name":"Trolley 102"}
                        """)
        ).andExpect(status().isCreated());
        mvc.perform(post("/api/trolley")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"code":"TR-102","name":"Trolley 102"}
                        """)
        ).andExpect(status().isConflict());
    }

    @Test
    void blankCodeReturnsBadRequest() throws Exception {
        mvc.perform(post("/api/trolley")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"code":"","name":"Trolley 101"}
                        """)
        ).andExpect(status().isBadRequest());
    }
    @Test
    void unknownTrolleyReturnsNotFound() throws Exception {
        mvc.perform(get("/api/trolley/999999")
                .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_VIEWER")))
        ).andExpect(status().isNotFound());
    }
    @Test
    void viewerCannotUpdateTrolley() throws Exception {
        mvc.perform(put("/api/trolley/1")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_VIEWER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":"TR-100","name":"Trolley 100", "active":true}
                                """))
                .andExpect(status().isForbidden());
    }

}
