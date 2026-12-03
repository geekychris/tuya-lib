package com.hitorro.tuya.build;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * BUILD-LJHQ4E: pr-check only reads steps from a top-level {@code commands:} map whose values are single
 * shell strings. The old file used top-level step keys holding lists, so pr-check found no commands, ran
 * nothing and reported SUCCESS.
 */
class CloudstackBuildFormatTest {

    private static List<String> lines() throws Exception {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null && !Files.isDirectory(dir.resolve("library"))) {
            dir = dir.getParent();
        }
        assertThat(dir).as("repository root").isNotNull();
        return Files.readAllLines(dir.resolve("cloudstack.build.yaml"));
    }

    @Test
    void stepsAreUnderTopLevelCommandsMapAsSingleStrings() throws Exception {
        List<String> lines = lines();
        assertThat(lines).as("top-level commands: map").anyMatch(l -> l.matches("commands:\\s*(#.*)?"));
        for (String step : List.of("setup", "build", "test", "verify")) {
            assertThat(lines).as("step '" + step + "' must be indented under commands:, not top-level")
                    .noneMatch(l -> l.matches(step + ":.*"));
            assertThat(lines).as("step '" + step + "' must be a single shell string")
                    .anyMatch(l -> l.matches("\\s+" + step + ":\\s+\\S.*"));
        }
        assertThat(lines).as("steps must not be YAML lists").noneMatch(l -> l.matches("\\s*-\\s+(mvn|npm)\\b.*"));
    }

    @Test
    void stackIsMavenLibrary() throws Exception {
        assertThat(lines()).anyMatch(l -> l.matches("stack:\\s*maven-library\\s*(#.*)?"));
    }
}
