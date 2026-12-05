package com.hitorro.tuya.server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** TUYALIB-3: unauthenticated device control and non-loopback default bind. */
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:tuya-auth-repro",
        "tuya.server.token=s3cret"
})
class ServerAuthReproTest {

    @Autowired MockMvc mvc;
    @Autowired Environment env;

    @Test
    void restWithoutTokenIsRefusedWhenTokenConfigured() throws Exception {
        int status = mvc.perform(get("/api/devices")).andReturn().getResponse().getStatus();
        assertEquals(401, status, "REST call without the configured token must be refused");
    }

    @Test
    void cloudRestWithoutTokenIsRefusedWhenTokenConfigured() throws Exception {
        int status = mvc.perform(get("/api/cloud/config")).andReturn().getResponse().getStatus();
        org.junit.jupiter.api.Assertions.assertTrue(status == 401 || status == 403,
                "cloud REST call without token must be refused, got " + status);
    }

    @Test
    void defaultBindAddressIsLoopback() {
        assertEquals("127.0.0.1", env.getProperty("server.address"));
    }
}
