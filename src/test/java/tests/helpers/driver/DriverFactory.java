package tests.helpers.driver;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import lombok.SneakyThrows;
import tests.helpers.testsRunner.ConfigFactory;

import java.net.URI;

public class DriverFactory {
    public static AppiumDriver createDriver(String platformName) {
        Platform platform = Platform.fromString(platformName);
        return switch (platform) {
            case ANDROID -> createAndroidDriver();
            case IOS -> createIosDriver();
        };
    }

    @SneakyThrows
    private static AndroidDriver createAndroidDriver() {
        var options = new UiAutomator2Options()
                .setApp(ConfigFactory.get().appPath("android"))
                .setAutoGrantPermissions(true);
        String deviceName = String.valueOf(ConfigFactory.get().deviceName("android"));
        if (deviceName != null && !deviceName.isBlank()) {
            options.setDeviceName(deviceName);
        }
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
    private static IOSDriver createIosDriver() {
        var options = new UiAutomator2Options()
                .setApp(ConfigFactory.get().appPath("android"))
                .setAutoGrantPermissions(true);
        String deviceName = String.valueOf(ConfigFactory.get().deviceName("android"));
        if (deviceName != null && !deviceName.isBlank()) {
            options.setDeviceName(deviceName);
        }
        options.setCapability("appium:settings[disableIdLocatorAutocompletion]", true);
        options.setCapability("appium:ignoreUnimportantViews", true);
        options.setCapability("appium:disableWindowAnimation", true);
        options.setCapability("appium:uiautomator2ServerLaunchTimeout", 120_000);
        options.setCapability("appium:uiautomator2ServerInstallTimeout", 120_000);
        options.setCapability("appium:adbExecTimeout", 120_000);
        options.setCapability("appium:autoGrantPermissions", true);

        return new IOSDriver(URI.create(ConfigFactory.get().appiumUrl()).toURL(), options);
    }
}
