package tests.helpers.testsRunner;

import java.time.Duration;
import java.util.Optional;

public interface TestsRunConfig {
    String appiumUrl();
    Duration appiumTimeout();
    String platform();
    Optional<String> deviceName(String platform);
    String appPath(String platform);
    Optional<String> simulatorUdid();
    String demoUsername();
    String demoUserPassword();
    String demoUserFullName();
}
