package com.hitorro.tuya.server;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootVersion;

/**
 * TUYALIB-4: the server must not stay on Spring Boot 3.4.5. The advisories on spring-boot,
 * spring-boot-autoconfigure, spring-data-commons, spring-web and spring-webmvc list no fixed
 * version, so the only remedy is moving to the newest maintained Boot line (3.5.x), which
 * brings newer managed Spring Data / Framework artifacts.
 */
class SpringStackAdvisoryTest {

    @Test
    void springBootIsOnLatestMaintainedLine() {
        String[] p = SpringBootVersion.getVersion().split("[.\\-]");
        int major = Integer.parseInt(p[0]);
        int minor = Integer.parseInt(p[1]);
        int patch = Integer.parseInt(p[2]);
        assertThat(major * 1_000_000 + minor * 1_000 + patch)
                .as("spring-boot resolves to %s but must be >= 3.5.16", SpringBootVersion.getVersion())
                .isGreaterThanOrEqualTo(3_005_016);
    }
}
