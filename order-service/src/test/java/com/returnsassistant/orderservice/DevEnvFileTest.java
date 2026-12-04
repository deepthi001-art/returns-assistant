package com.returnsassistant.orderservice;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Configuration;

/**
 * The dev profile reads settings from the .env file (see application-dev.properties).
 * Starts only Spring's configuration loading: no database, no web server.
 * Uses a temporary env file and a test-only key, so the developer's real .env is never read.
 */
class DevEnvFileTest {

    /** An empty configuration: nothing to start except the settings themselves. */
    @Configuration(proxyBeanMethods = false)
    static class NoBeans {
    }

    @TempDir
    Path tempDir;

    @AfterEach
    void clearOverride() {
        System.clearProperty("ORDERS_ENV_FILE");
    }

    @Test
    void devProfileLoadsSettingsFromEnvFile() throws Exception {
        Path envFile = tempDir.resolve(".env");
        Files.writeString(envFile, "# a comment line\nENV_FILE_TEST_KEY=loaded-from-env-file\n");
        System.setProperty("ORDERS_ENV_FILE", envFile.toString());

        try (ConfigurableApplicationContext context = start("dev")) {
            assertThat(context.getEnvironment().getProperty("ENV_FILE_TEST_KEY"))
                    .isEqualTo("loaded-from-env-file");
        }
    }

    @Test
    void devProfileStillStartsWhenEnvFileIsMissing() {
        System.setProperty("ORDERS_ENV_FILE", tempDir.resolve("does-not-exist.env").toString());

        try (ConfigurableApplicationContext context = start("dev")) {
            assertThat(context.getEnvironment().getProperty("ENV_FILE_TEST_KEY")).isNull();
        }
    }

    @Test
    void defaultProfileIgnoresEnvFile() throws Exception {
        Path envFile = tempDir.resolve(".env");
        Files.writeString(envFile, "ENV_FILE_TEST_KEY=loaded-from-env-file\n");
        System.setProperty("ORDERS_ENV_FILE", envFile.toString());

        try (ConfigurableApplicationContext context = start()) {
            assertThat(context.getEnvironment().getProperty("ENV_FILE_TEST_KEY")).isNull();
        }
    }

    private static ConfigurableApplicationContext start(String... profiles) {
        return new SpringApplicationBuilder(NoBeans.class)
                .web(WebApplicationType.NONE)
                .profiles(profiles)
                .logStartupInfo(false)
                .run();
    }
}
