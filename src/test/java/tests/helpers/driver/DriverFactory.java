package tests.helpers.driver;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import lombok.SneakyThrows;
import tests.helpers.testsRunner.ConfigFactory;
import java.net.URI;
import java.time.Duration;

public class DriverFactory {
    public static AppiumDriver createDriver(String platformName, DevicePool.Device device) {
        Platform platform = Platform.fromString(platformName);
        return switch (platform) {
            case ANDROID -> createAndroidDriver(device);
            case IOS -> createIosDriver(device);
        };
    }

    @SneakyThrows
    private static AndroidDriver createAndroidDriver(DevicePool.Device device) {
        var options = new UiAutomator2Options()
                .setAutomationName("UiAutomator2")
                .setApp(ConfigFactory.get().appPath("android"))
                .setAutoGrantPermissions(true);

        ConfigFactory.get().deviceName("android")
                .filter(deviceName -> !deviceName.isBlank())
                .ifPresent(options::setDeviceName);

        if (!device.udid().isBlank()) {
            options.setUdid(device.udid());
        }
        options.setSystemPort(8200 + device.index());

        options.setCapability("appium:settings[disableIdLocatorAutocompletion]", true);
        options.setCapability("appium:ignoreUnimportantViews", true);
        options.setCapability("appium:disableWindowAnimation", true);
        options.setCapability("appium:uiautomator2ServerLaunchTimeout", 120_000);
        options.setCapability("appium:uiautomator2ServerInstallTimeout", 120_000);
        options.setCapability("appium:adbExecTimeout", 120_000);
        options.setCapability("appium:autoGrantPermissions", true);

        return new AndroidDriver(URI.create(ConfigFactory.get().appiumUrl()).toURL(), options);
    }

    @SneakyThrows
    private static IOSDriver createIosDriver(DevicePool.Device device) {
        var options = new XCUITestOptions()
                .setAutomationName("XCUITest")
                .setApp(ConfigFactory.get().appPath("ios"))
                .setWdaLaunchTimeout(Duration.ofMinutes(5))
                .setAutoAcceptAlerts(true);

        ConfigFactory.get().deviceName("ios")
                .filter(deviceName -> !deviceName.isBlank())
                .ifPresent(options::setDeviceName);

        if (!device.udid().isBlank()) {
            options.setUdid(device.udid());
        }
        options.setWdaLocalPort(8100 + device.index());
        options.setDerivedDataPath("target/wda-" + device.index());

        options.setCapability("appium:simulatorStartupTimeout", 600_000);
        options.setCapability("appium:shutdownOtherSimulators", false);
        options.setCapability("appium:isHeadless", true);

        return new IOSDriver(URI.create(ConfigFactory.get().appiumUrl()).toURL(), options);
    }
}
