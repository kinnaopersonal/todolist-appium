package tests.helpers;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import tests.helpers.testsRunner.ConfigFactory;

import java.time.Duration;

public final class UiElement {
    private final AppiumDriver driver;
    private final By locator;

    public UiElement(AppiumDriver driver, By locator) {
        this.driver = driver;
        this.locator = locator;
    }

    private WebElement find() {
        return new WebDriverWait(driver, Duration.ofSeconds(ConfigFactory.get().appiumTimeout()))
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public String text() {
        WebElement element = find();
        if (driver instanceof AndroidDriver) {
            String desc = element.getAttribute("content-desc");
            if (desc != null && !desc.isEmpty()) {
                return desc;
            }
        }
        return element.getText();
    }

    public void click() {
        find().click();
    }

    public void fill(String value) {
        WebElement element = find();
        element.click();
        element.sendKeys(value);
    }
}
