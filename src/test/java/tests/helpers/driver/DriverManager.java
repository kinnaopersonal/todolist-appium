package tests.helpers.driver;

import io.appium.java_client.AppiumDriver;

public class DriverManager {
    private static final ThreadLocal<AppiumDriver> driverThreadLocal = new ThreadLocal<>();
    private static final ThreadLocal<DevicePool.Device> deviceThreadLocal = new ThreadLocal<>();

    public static void initDriver(String platform) {
        DevicePool.Device device = DevicePool.acquire();
        deviceThreadLocal.set(device);
        driverThreadLocal.set(DriverFactory.createDriver(platform, device));
    }

    public static AppiumDriver getDriver() {
        return driverThreadLocal.get();
    }

    public static void quitDriver() {
        try {
            if (driverThreadLocal.get() != null) {
                driverThreadLocal.get().quit();
            }
        } finally {
            driverThreadLocal.remove();
            DevicePool.Device device = deviceThreadLocal.get();
            if (device != null) {
                deviceThreadLocal.remove();
                DevicePool.release(device);
            }
        }
    }
}
