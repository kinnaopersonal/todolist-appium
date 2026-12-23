package tests.screens;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.TimeoutException;
import tests.helpers.UiElement;

public class ToDoListScreen {
    private final AppiumDriver driver;
    private static final String TODO_NAME_PREFIX = "todo_name_";
    public final UiElement titleText;
    private final UiElement addItemButton;
    private final UiElement itemNameInput;
    private final UiElement itemStatusDropdownButton;
    private final UiElement itemStatusNewOption;
    private final UiElement itemStatusInProgreesOption;
    private final UiElement itemStatusDoneOption;
    private final UiElement itemSaveButton;

    public ToDoListScreen(AppiumDriver driver) {
        this.driver = driver;
        titleText = new UiElement(driver, AppiumBy.id("todo_title"));
        addItemButton = new UiElement(driver, AppiumBy.id("add_item_button"));
        itemNameInput = new UiElement(driver, AppiumBy.id("item_name_field"));
        itemStatusDropdownButton = new UiElement(driver, AppiumBy.id("item_status_dropdown"));
        itemStatusNewOption = new UiElement(driver, AppiumBy.id("item_status_option_New"));
        itemStatusInProgreesOption = new UiElement(driver, AppiumBy.id("item_status_option_In Progress"));
        itemStatusDoneOption = new UiElement(driver, AppiumBy.id("item_status_option_Done"));
        itemSaveButton = new UiElement(driver, AppiumBy.id("item_save_button"));
    }

    public final UiElement todoText(long id) {
        return new UiElement(driver, AppiumBy.id(TODO_NAME_PREFIX + id));
    }

    public final long displayedItemsCount() {
        long counter = 0;
        try {
            do {
                if (new UiElement(driver, AppiumBy.id(TODO_NAME_PREFIX + (counter + 1))).isDisplayed()) {
                    counter++;
                }
            }
            while (counter < 1000);
        }
        catch (TimeoutException ignored) {

        }

        return counter;
    }

    public final void addNew(String itemName, String status) {
        addItemButton.click();
        itemNameInput.fill(itemName);
        itemStatusDropdownButton.click();
        ToDoStatus newStatus = ToDoStatus.fromString(status);
        switch (newStatus) {
            case NEW -> itemStatusNewOption.click();
            case IN_PROGRESS -> itemStatusInProgreesOption.click();
            case DONE -> itemStatusDoneOption.click();
        }
        itemSaveButton.click();
    }


}
