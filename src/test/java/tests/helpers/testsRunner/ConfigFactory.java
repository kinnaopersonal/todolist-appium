package tests.helpers.testsRunner;

import lombok.experimental.UtilityClass;

@UtilityClass
public class ConfigFactory {
    private final TestsRunConfig INSTANCE = createConfig();

    public TestsRunConfig get() {
        return INSTANCE;
    }

    private TestsRunConfig createConfig() {
        return "true".equalsIgnoreCase(System.getenv("CI"))
                ? new CiConfig()
                : new LocalConfig();
    }
}
