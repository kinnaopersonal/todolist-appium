package tests;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import lombok.SneakyThrows;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import tests.helpers.UiElement;
import tests.helpers.driver.DriverManager;
import tests.helpers.testsRunner.ConfigFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class BaseTest {

    @BeforeMethod(alwaysRun = true)
    @SneakyThrows
    public void setUp() {
        DriverManager.initDriver(ConfigFactory.get().platform());
        dismissAnrIfPresent();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            saveScreenshot(result.getName());
            System.out.println("=======TEST FAILED: =======");
            System.out.println(getDriver().getPageSource());
            System.out.println("===========================");
        }
        DriverManager.quitDriver();
    }

    protected AppiumDriver getDriver() {
        return DriverManager.getDriver();
    }

    private void saveScreenshot(String testName) {
        try {
            byte[] png = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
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
            UiElement waitButton = new UiElement(getDriver(), AppiumBy.id("android:id/aerr_wait"));
            waitButton.click();
        }
        catch (Exception ignored)
        {

        }
        /* try {
            var waitBtn = getDriver().findElements(
                    AppiumBy.xpath("//*[@resource-id='android:id/aerr_wait' or @text='Wait']"));
            if (!waitBtn.isEmpty()) {
                waitBtn.get(0).click();
                return;
            }
            var close = getDriver().findElements(
                    AppiumBy.xpath("//*[@resource-id='android:id/aerr_close' or @text='Close app']"));
            if (!close.isEmpty()) close.get(0).click();
        } catch (RuntimeException ignored) {
        } */
    }
}
