package tests.helpers;

import io.appium.java_client.AppiumDriver;
import lombok.experimental.UtilityClass;
import tests.screens.LoginScreen;
import tests.screens.RegisterScreen;
import tests.screens.ToDoListScreen;

@UtilityClass
public class UserManagement {
    public ToDoListScreen login(AppiumDriver driver, String username, String password) {
        LoginScreen loginScreen = new LoginScreen(driver);
        loginScreen.usernameInput.fill(username);
        loginScreen.passwordInput.fill(password);
        loginScreen.loginButton.click();
        return new ToDoListScreen(driver);
    }

    public LoginScreen register(AppiumDriver driver, String fullName, String username, String password) {
        LoginScreen loginScreen = new LoginScreen(driver);
        loginScreen.registerButton.click();
        RegisterScreen registerScreen = new RegisterScreen(driver);
        registerScreen.fullNameInput.fill(fullName);
        registerScreen.usernameInput.fill(username);
        registerScreen.passwordInput.fill(password);
        registerScreen.confirmPasswordInput.fill(password);
        registerScreen.registerButton.click();
        return new LoginScreen(driver);
    }
}
