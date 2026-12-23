package tests.screens;

public enum ToDoStatus {
    NEW,
    IN_PROGRESS,
    DONE;

    public static ToDoStatus fromString(String value) {
        return ToDoStatus.valueOf(value.trim().toUpperCase().replace(' ', '_'));
    }
}
