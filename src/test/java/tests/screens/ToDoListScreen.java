package tests.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import tests.helpers.UiElement;

public class ToDoListScreen {
    public final UiElement titleText;
    public ToDoListScreen(AppiumDriver driver) {
        titleText = new UiElement(driver, AppiumBy.id("todo_title"));
    }
}
