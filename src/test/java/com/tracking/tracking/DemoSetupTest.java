package com.tracking.tracking;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@SpringBootTest(properties = {
        "app.jwt.secret=MDEyMzQ1Njc4OTAxMjM0NTY3ODkwMTIzNDU2Nzg5MDE=",
        "app.demo.enabled=true"
})
class DemoSetupTest {

    @Autowired
    MockMvc mvc;

    @Test
    void demoVisitorCanOnlyLook() throws Exception {
        // 1. log in with the demo account, and keep the token
        String body = mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"demo@demo.com","password":"demo1234"}
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(body, "$.accessToken");

        // 2. looking is allowed
        mvc.perform(get("/api/trolley").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        // 3. changing something is not
        mvc.perform(post("/api/trolley")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":"TR-600","name":"Trolley 600"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void strangerCannotCreateAnAccount() throws Exception {
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"stranger@test.com","password":"fake-password-123","firstName":"Some","lastName":"Stranger"}
                                """))
                .andExpect(status().isUnauthorized());
    }
}
