package tests.helpers.driver;

public enum Platform {
    ANDROID,
    IOS;

    public static Platform fromString(String value) {
        return Platform.valueOf(value.trim().toUpperCase());
    }
}
