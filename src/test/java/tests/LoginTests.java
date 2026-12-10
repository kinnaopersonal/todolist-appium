package tests;

import io.appium.java_client.AppiumBy;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTests extends BaseTest {
    @Test(description = "Start the app and check the button name")
    public void test1() {
        UiElement loginButton = new UiElement(driver, AppiumBy.id("login_button"));
        Assert.assertEquals(loginButton.text(), "Login");
    }
}
