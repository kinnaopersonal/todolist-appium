package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import tests.helpers.UserManagement;
import tests.helpers.testsRunner.ConfigFactory;
import tests.screens.ToDoListScreen;

public class ToDoListTests extends BaseTest {
    private final String demoUserName = ConfigFactory.get().demoUsername();
    private final String demoUserPassword = ConfigFactory.get().demoUserPassword();
    private final String demoUserFullName = ConfigFactory.get().demoUserFullName();

    @Test(description = "Demo user sees his full name in the Todo List screen title")
    public void todoListTitleForDemoUserIsCorrect(){
        ToDoListScreen todoListScreen = UserManagement.login(getDriver(), demoUserName, demoUserPassword);

        Assert.assertEquals(todoListScreen.titleText.text(), demoUserFullName);
    }

    @Test(description = "Demo user has 3 records with correct names")
    public void demoUserHasCorrectToDoList() {
        ToDoListScreen todoListScreen = UserManagement.login(getDriver(), demoUserName, demoUserPassword);

        SoftAssert softly = new SoftAssert();
        softly.assertEquals(todoListScreen.displayedItemsCount(), 3);
        softly.assertEquals(todoListScreen.todoText(1).text(), "Install the latest Java Development Kit (JDK) and a beginner-friendly code editor like IntelliJ IDEA Community Edition or VS Code, then write a simple \"Hello, World!\" program to test it");
        softly.assertEquals(todoListScreen.todoText(2).text(), "Practice declaring variables, using basic data types, and controlling program flow with `if/else` statements and `for`/`while` loops");
        softly.assertEquals(todoListScreen.todoText(3).text(), "Study how Java organizes code using classes and objects, focusing on the four main pillars: encapsulation, inheritance, polymorphism, and abstraction");
        softly.assertAll();
    }

    @Test(description = "Newly added item is displayed with correct data; quantity of items increases")
    public void addingOfItemsToList(){
        ToDoListScreen todoListScreen = UserManagement.login(getDriver(), demoUserName, demoUserPassword);
        todoListScreen.addNew("Test item", "In Progress");

        SoftAssert softly = new SoftAssert();
        softly.assertEquals(todoListScreen.displayedItemsCount(), 4);
        softly.assertEquals(todoListScreen.todoText(4).text(), "Test item");
        softly.assertAll();
    }
}
