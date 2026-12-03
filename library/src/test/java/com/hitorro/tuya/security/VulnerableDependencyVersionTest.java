package com.hitorro.tuya.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.core.Version;
import org.junit.jupiter.api.Test;

/** TUYALIB-1: the library must resolve fixed versions of its vulnerable dependencies. */
class VulnerableDependencyVersionTest {

    private static int[] parse(String v) {
        String[] p = v.split("[.\\-]");
        return new int[] {Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2])};
    }

    private static boolean atLeast(int[] actual, int... min) {
        for (int i = 0; i < 3; i++) {
            if (actual[i] != min[i]) return actual[i] > min[i];
        }
        return true;
    }

    private static void assertAtLeast(String name, String actual, int... min) {
        assertThat(atLeast(parse(actual), min))
                .as("%s resolves to %s but must be >= %d.%d.%d", name, actual, min[0], min[1], min[2])
                .isTrue();
    }

    @Test
    void jacksonDatabindIsFixed() {
        Version v = com.fasterxml.jackson.databind.cfg.PackageVersion.VERSION;
        assertAtLeast("jackson-databind", v.getMajorVersion() + "." + v.getMinorVersion() + "." + v.getPatchLevel(), 2, 18, 11);
    }

    @Test
    void jacksonCoreIsFixed() {
        Version v = com.fasterxml.jackson.core.json.PackageVersion.VERSION;
        assertAtLeast("jackson-core", v.getMajorVersion() + "." + v.getMinorVersion() + "." + v.getPatchLevel(), 2, 18, 11);
    }

    @Test
    void assertjIsFixed() throws Exception {
        java.util.Properties props = new java.util.Properties();
        try (var in = getClass().getResourceAsStream("/META-INF/maven/org.assertj/assertj-core/pom.properties")) {
            assertThat(in).as("assertj-core pom.properties").isNotNull();
            props.load(in);
        }
        assertAtLeast("assertj-core", props.getProperty("version"), 3, 27, 7);
    }
}
