package tests;

import java.nio.file.Path;
import java.nio.file.Paths;

public class Config {
    private Config() {}

    private static String get(String prop, String env, String def) {
        String v = System.getProperty(prop);
        if (v == null || v.isBlank()) v = System.getenv(env);
        return (v == null || v.isBlank()) ? def : v.trim();
    }

    public static String platform() {
        String p = get("platform", "PLATFORM", "android").toLowerCase();
        if (!p.equals("android") && !p.equals("ios")) {
            throw new IllegalArgumentException("platform must be android or ios, but not: " + p);
        }
        return p;
    }

    public static boolean isIos() {
        return platform().equals("ios");
    }

    public static String appiumUrl() {
        return get("appium.url", "APPIUM_URL", "http://127.0.0.1:4723");
    }

    public static String appPath() {
        Path appRepo = Paths.get(get("app.repo.dir", "APP_REPO_DIR", "../todolist")).toAbsolutePath().normalize();
        String def = isIos()
                ? appRepo.resolve("build/ios/iphonesimulator/Runner.app").toString()
                : appRepo.resolve("build/app/outputs/flutter-apk/app-debug.apk").toString();
        return get("app.path", "APP_PATH", def);
    }

    public static String androidDeviceName() {
        return get("android.device.name", "ANDROID_DEVICE_NAME", "emulator-5554");
    }

    public static String androidUdid() {
        return get("android.udid", "ANDROID_UDID", null);
    }

    public static String iosDeviceName() {
        return get("ios.device.name", "IOS_DEVICE_NAME", "iPhone 18 Pro");
    }

    public static String iosUdid() {
        return get("sim.udid", "SIM_UDID", null);
    }

    public static String iosPlatformVersion() {
        return get("ios.platform.version", "IOS_PLATFORM_VERSION", null);
    }
}
