package com.hitorro.tuya.build;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/** TUYALIB-2: Jenkins pr-check needs a cloudstack.build.yaml at the repo root naming a stack and commands. */
class CloudstackBuildFileTest {

    private static Path buildFile() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null && !Files.exists(dir.resolve("pom.xml").resolveSibling("library"))) {
            dir = dir.getParent();
        }
        assertThat(dir).as("repository root (directory containing library/)").isNotNull();
        return dir.resolve("cloudstack.build.yaml");
    }

    @Test
    void buildFileExistsAtRepositoryRoot() {
        assertThat(buildFile()).as("Jenkins fails with 'No stack recognised' without this file").exists();
    }

    @Test
    void buildFileNamesStackAndCommands() throws Exception {
        String yaml = Files.readString(buildFile());
        assertThat(yaml).containsPattern("(?m)^stack:\\s*\\S+");
        assertThat(yaml).contains("setup").contains("build").contains("test").contains("verify");
    }
}
