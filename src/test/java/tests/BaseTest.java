package tests;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import tests.helpers.testsRunner.ConfigFactory;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

public class BaseTest {

    protected AppiumDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() throws MalformedURLException {
        driver = createDriver();
        dismissAnrIfPresent();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (driver != null) {
            if (result.getStatus() == ITestResult.FAILURE) {
                saveScreenshot(result.getName());
            }
            driver.quit();
        }
    }

    private static AppiumDriver createDriver() throws MalformedURLException {
        URL url = URI.create(ConfigFactory.get().appiumUrl()).toURL();
        return ConfigFactory.get().platform().equalsIgnoreCase("ios") ? createIosDriver(url) : createAndroidDriver(url);
    }

    private static AppiumDriver createAndroidDriver(URL url) {
        var options = new UiAutomator2Options()
                .setApp(ConfigFactory.get().appPath("android"))
                .setAutoGrantPermissions(true);
        String deviceName = String.valueOf(ConfigFactory.get().deviceName("android"));
        if (!deviceName.isEmpty()) {
            options.setDeviceName(deviceName);
        }
        options.setCapability("appium:settings[disableIdLocatorAutocompletion]", true);
        options.setCapability("appium:ignoreUnimportantViews", true);
        options.setCapability("appium:disableWindowAnimation", true);
        options.setCapability("appium:uiautomator2ServerLaunchTimeout", 120_000);
        options.setCapability("appium:uiautomator2ServerInstallTimeout", 120_000);
        options.setCapability("appium:adbExecTimeout", 120_000);
        options.setCapability("appium:autoGrantPermissions", true);

        /* if (Config.androidUdid() != null) {
            options.setUdid(Config.androidUdid());
        } */
        return new AndroidDriver(url, options);
    }

    private static AppiumDriver createIosDriver(URL url) {
        var options = new XCUITestOptions()
                .setApp(ConfigFactory.get().appPath("ios"))
                .setWdaLaunchTimeout(Duration.ofMinutes(5))
                .setAutoAcceptAlerts(true);

        String deviceName = String.valueOf(ConfigFactory.get().deviceName("ios"));
        if (!deviceName.isEmpty()) {
            options.setDeviceName(deviceName);
        }

        String udid = String.valueOf(ConfigFactory.get().simulatorUdid());
        if (!udid.isEmpty()) {
            options.setUdid(udid);
        }

        /* if (Config.iosPlatformVersion() != null) {
            options.setPlatformVersion(Config.iosPlatformVersion());
        } */
        options.setCapability("appium:simulatorStartupTimeout", 600_000);
        options.setCapability("appium:shutdownOtherSimulators", false);
        options.setCapability("appium:isHeadless", true);
        return new IOSDriver(url, options);
    }

    private void saveScreenshot(String testName) {
        try {
            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Path dir = Paths.get("target", "screenshots");
            Files.createDirectories(dir);
            Files.write(dir.resolve(ConfigFactory.get().platform() + "-" + testName + ".png"), png);
        } catch (IOException | RuntimeException e) {
            System.err.println("Screenshot couldn't be saved: " + e.getMessage());
        }
    }

    private void dismissAnrIfPresent() {
        if (ConfigFactory.get().platform().equalsIgnoreCase("ios")) return;
        try {
            var waitBtn = driver.findElements(
                    AppiumBy.xpath("//*[@resource-id='android:id/aerr_wait' or @text='Wait']"));
            if (!waitBtn.isEmpty()) {
                waitBtn.get(0).click();
                return;
            }
            var close = driver.findElements(
                    AppiumBy.xpath("//*[@resource-id='android:id/aerr_close' or @text='Close app']"));
            if (!close.isEmpty()) close.get(0).click();
        } catch (RuntimeException ignored) {
        }
    }
}
