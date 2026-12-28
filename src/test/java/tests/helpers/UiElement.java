package tests.helpers;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import tests.helpers.testsRunner.ConfigFactory;

import java.time.Duration;
import java.util.Collections;

public final class UiElement {
    private final AppiumDriver driver;
    private final By locator;
    private final int MAX_SWIPES = 10;

    public UiElement(AppiumDriver driver, By locator) {
        this.driver = driver;
        this.locator = locator;
    }

    public UiElement(AppiumDriver driver, By androidLocator, By iosLocator) {
        this.driver = driver;
        this.locator = (driver instanceof AndroidDriver) ? androidLocator : iosLocator;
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

    public boolean isDisplayed() {
        return find().isDisplayed();
    }

    private WebElement find() {

            String previousScreenSource = "";

            for (int i = 0; i < MAX_SWIPES; i++) {
                try {
                    return new WebDriverWait(driver, ConfigFactory.get().appiumTimeout())
                            .until(ExpectedConditions.visibilityOfElementLocated(locator));
                }
                catch (NoSuchElementException ignored) {
                }

                String currentScreenSource = driver.getPageSource();
                assert currentScreenSource != null;
                if (currentScreenSource.equals(previousScreenSource)) {
                    break;
                }
                previousScreenSource = currentScreenSource;

                swipe(driver, "DOWN");
            }

            throw new NoSuchElementException("Element not found: " + locator);

    }


    private void swipe(AppiumDriver driver, String direction) {
        Dimension size = driver.manage().window().getSize();
        int startX = size.width / 2;
        int endX = size.width / 2;
        int startY = size.height / 2;
        int endY = size.height / 2;

        switch (direction.toUpperCase()) {
            case "UP":
                startY = (int) (size.height * 0.8);
                endY = (int) (size.height * 0.2);
                break;
            case "DOWN":
                startY = (int) (size.height * 0.2);
                endY = (int) (size.height * 0.8);
                break;
            case "LEFT":
                startX = (int) (size.width * 0.8);
                endX = (int) (size.width * 0.2);
                break;
            case "RIGHT":
                startX = (int) (size.width * 0.2);
                endX = (int) (size.width * 0.8);
                break;
            default:
                throw new IllegalArgumentException("Invalid direction: " + direction);
        }

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);

        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(new Pause(finger, Duration.ofMillis(100)));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(500), PointerInput.Origin.viewport(), endX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Collections.singletonList(swipe));
    }
}
