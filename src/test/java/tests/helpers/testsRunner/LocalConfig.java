package tests.helpers.testsRunner;

import lombok.SneakyThrows;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Optional;
import java.util.Properties;

public class LocalConfig implements TestsRunConfig {
    private final Properties properties = new Properties();

    @SneakyThrows
    public LocalConfig() {
        Path configPath = Path.of("local.properties");
        if (!Files.exists(configPath)) {
            throw new IllegalStateException("Missing local.properties in project root: " + configPath.toAbsolutePath());
        }
        try (InputStream is = Files.newInputStream(configPath)) {
            properties.load(is);
        }
    }
    @Override
    public String appiumUrl() {
        return getRequired("appium.url");
    }

    @Override
    public Duration appiumTimeout() {
        return Duration.ofSeconds(Integer.parseInt(getRequired("appium.driver.timeout")));
    }

    @Override
    public String platform() {
        return getRequired("platform");
    }

    @Override
    public Optional<String> deviceName(String platform) {
        return switch (platform) {
            case "android" -> Optional.of(getRequired("android.device.name"));
            case "ios" -> Optional.of(getRequired("ios.device.name"));
            default -> throw  new RuntimeException("Unknown platform name");
        };
    }

    @Override
    public String appPath(String platform) {
        return switch (platform) {
            case "android" -> Paths.get(getRequired("android.app")).toAbsolutePath().normalize().toString();
            case "ios" -> Paths.get(getRequired("ios.app")).toAbsolutePath().normalize().toString();
            default -> throw  new RuntimeException("Unknown platform name");
        };
    }

    @Override
    public Optional<String> simulatorUdid() {
        return Optional.empty();
    }

    @Override
    public String demoUsername() {
        return getRequired("demo.username");
    }

    @Override
    public String demoUserPassword() {
        return getRequired("demo.user.password");
    }


    @Override
    public String demoUserFullName() {
        return getRequired("demo.user.full.name");
    }

    private String getRequired(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required property '" + key + "' in local.properties");
        }
        return value.trim();
    }
}
