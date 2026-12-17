package tests.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import tests.helpers.UiElement;

public class LoginScreen {
    public final UiElement loginButton;
    public final UiElement usernameInput;
    public final UiElement passwordInput;
    public final UiElement registerButton;
    public final UiElement errorText;

    public LoginScreen(AppiumDriver driver) {
        loginButton = new UiElement(driver, AppiumBy.id("login_button"));
        usernameInput = new UiElement(driver, AppiumBy.id("login_username"));
        passwordInput = new UiElement(driver, AppiumBy.id("login_password"));
        registerButton = new UiElement(driver, AppiumBy.id("go_to_register_button"));
        errorText = new UiElement(driver, AppiumBy.id("login_error"));
    }


}
