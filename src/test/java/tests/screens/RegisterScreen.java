package tests.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import tests.helpers.UiElement;

public class RegisterScreen {
    public final UiElement fullNameInput;
    public final UiElement usernameInput;
    public final UiElement passwordInput;
    public final UiElement confirmPasswordInput;
    public final UiElement registerButton;
    public final UiElement fullNameErrorText;
    public final UiElement usernameErrorText;
    public final UiElement passwordErrorText;
    public final UiElement confirmPasswordErrorText;

    public RegisterScreen(AppiumDriver driver) {
        fullNameInput = new UiElement(driver, AppiumBy.id("register_full_name"));
        usernameInput = new UiElement(driver, AppiumBy.id("register_username"));
        passwordInput = new UiElement(driver, AppiumBy.id("register_password"));
        confirmPasswordInput = new UiElement(driver, AppiumBy.id("register_confirm_password"));
        registerButton = new UiElement(driver, AppiumBy.id("register_button"));
        fullNameErrorText = new UiElement(driver, AppiumBy.id("register_full_name_error"));
        usernameErrorText = new UiElement(driver, AppiumBy.id("register_username_error"));
        passwordErrorText = new UiElement(driver, AppiumBy.id("register_password_error"));
        confirmPasswordErrorText = new UiElement(driver, AppiumBy.id("register_confirm_password_error"));
    }
}
