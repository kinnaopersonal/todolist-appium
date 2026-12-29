package tests.helpers.testsRunner;

import lombok.SneakyThrows;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;

public class CiConfig implements TestsRunConfig {
    private final Properties properties = new Properties();

    @SneakyThrows
    public CiConfig() {
        Path configPath = Path.of("ci.properties");
        if (!Files.exists(configPath)) {
            throw new IllegalStateException("Missing ci.properties in project root: " + configPath.toAbsolutePath());
        }
        try (InputStream is = Files.newInputStream(configPath)) {
            properties.load(is);
        }
    }

    @Override
    public String appiumUrl() {
        return Objects.requireNonNullElseGet(getSystemProperty("appium.url"), () -> System.getenv("APPIUM_URL"));
    }

    @Override
    public Duration appiumTimeout() {;
        return Duration.ofSeconds(Integer.parseInt(Objects.requireNonNullElseGet(getSystemProperty("appium.driver.timeout"), () -> System.getenv("APPIUM_DRIVER_TIMEOUT"))));
    }

    @Override
    public String platform() {
        return Objects.requireNonNullElseGet(getSystemProperty("platform"), () -> System.getenv("PLATFORM"));
    }

    @Override
    public Optional<String> deviceName(String platform) {
        return Optional.empty();
    }

    @Override
    public String appPath(String platform) {
        return Objects.requireNonNullElseGet(getSystemProperty("app.path"), () -> System.getenv("APP_PATH"));
    }

    @Override
    public Optional<String> simulatorUdid() {
        return Optional.ofNullable(getSystemProperty("sim.udid"))
                .or(() -> Optional.ofNullable(System.getenv("SIM_UDID")));
    }

    @Override
    public String demoUsername() {
        return getRequired("demo.username");
    }

    @Override
    public String demoUserPassword() {
        return System.getenv("DEMO_USER_PASSWORD");
    }

    @Override
    public String demoUserFullName() {
        return getRequired("demo.user.full.name");
    }

    private String getRequired(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required property '" + key + "' in ci.properties");
        }
        return value.trim();
    }
}
