package tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import tests.helpers.UserManagement;
import tests.helpers.driver.DriverManager;
import tests.helpers.testsRunner.ConfigFactory;
import tests.screens.LoginScreen;
import tests.screens.ToDoListScreen;

public class LoginTests extends BaseTest {
    private final String demoUserName = ConfigFactory.get().demoUsername();
    private final String demoUserPassword = ConfigFactory.get().demoUserPassword();
    private final String demoUserFullName = ConfigFactory.get().demoUserFullName();
    @DataProvider(name = "loginErrors")
    public Object[][] provideLoginData() {
        return new Object[][] {
                { "Empty username and password", "", "", "Invalid username or password" },
                { "Empty password", "user", "", "Invalid username or password" },
                { "Empty username", "", "12345678", "Invalid username or password" },
                { "Non-existent user", "non_existent", "12345678", "Invalid username or password" },
                { "Correct username and incorrect password", demoUserName, "incorrect-psw", "Invalid username or password" }
        };
    }

    @Test(description = "Login screen title is Login")
    public void loginScreenTitleIsCorrect() {
        LoginScreen loginScreen = new LoginScreen(getDriver());

        Assert.assertEquals(loginScreen.loginScreenTitle.text(), "Login");
    }

    @Test(dataProvider = "loginErrors", description = "Error message is shown when trying to login with incorrect credentials")
    public void loginWithIncorrectCredentials(String testName, String userName, String password, String errorText) {
        LoginScreen loginScreen = new LoginScreen(getDriver());
        loginScreen.usernameInput.fill(userName);
        loginScreen.passwordInput.fill(password);
        loginScreen.loginButton.click();

        Assert.assertEquals(loginScreen.errorText.text(), errorText);
    }

    @Test(description = "Login with correct credentials is success, ToDo List is opened with user's Full Name in the title")
    public void loginWithCorrectCredentials(){
        LoginScreen loginScreen = new LoginScreen(getDriver());
        loginScreen.usernameInput.fill(demoUserName);
        loginScreen.passwordInput.fill(demoUserPassword);
        loginScreen.loginButton.click();

        ToDoListScreen toDoListScreen = new ToDoListScreen(getDriver());

        Assert.assertEquals(toDoListScreen.titleText.text(), demoUserFullName);
    }

    @Test(description = "Login with newly registered user, ToDo List is opened with user's Full Name in the title")
    public void loginWithNewlyRegisteredUser(){
        String fullName = "Saige Fuentes";
        String username = "s_fuentes";
        String password = "Qwerty123!";
        LoginScreen loginScreen = UserManagement.register(getDriver(), fullName, username, password);
        loginScreen.usernameInput.fill(username);
        loginScreen.passwordInput.fill(password);
        loginScreen.loginButton.click();
        ToDoListScreen toDoListScreen = new ToDoListScreen(DriverManager.getDriver());

        Assert.assertEquals(toDoListScreen.titleText.text(), fullName);
    }
}
