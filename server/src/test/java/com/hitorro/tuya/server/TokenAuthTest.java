package com.hitorro.tuya.server;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** TUYALIB-3: token is required on REST and the WS handshake; correct token is accepted. */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:tuya-auth-test",
        "tuya.server.token=s3cret"
})
class TokenAuthTest {

    @Autowired MockMvc mvc;

    @Test
    void wrongTokenRefused() throws Exception {
        mvc.perform(get("/api/devices").header("Authorization", "Bearer nope"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void bearerAndHeaderAndQueryTokensAccepted() throws Exception {
        mvc.perform(get("/api/devices").header("Authorization", "Bearer s3cret"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/devices").header("X-Tuya-Token", "s3cret"))
                .andExpect(status().isOk());
        mvc.perform(get("/api/devices").param("token", "s3cret"))
                .andExpect(status().isOk());
    }

    @Test
    void websocketHandshakeWithoutTokenRefused() throws Exception {
        mvc.perform(get("/ws/devices")).andExpect(status().isUnauthorized());
    }
}
