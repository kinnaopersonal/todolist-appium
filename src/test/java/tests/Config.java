package tests;

import java.nio.file.Path;
import java.nio.file.Paths;

public class Config {
    private Config() {}

    private static final java.util.Properties LOCAL = loadLocal();

    private static java.util.Properties loadLocal() {
        var props = new java.util.Properties();
        Path file = Paths.get(System.getProperty("local.config", "local.properties"));
        if (java.nio.file.Files.isRegularFile(file)) {
            try (var in = java.nio.file.Files.newInputStream(file)) {
                props.load(in);
            } catch (java.io.IOException e) {
                System.err.println("Couldn't read " + file + ": " + e.getMessage());
            }
        }
        return props;
    }

    private static String get(String prop, String env, String def) {
        String v = System.getProperty(prop);
        if (v == null || v.isBlank()) v = System.getenv(env);
        if (v == null || v.isBlank()) v = LOCAL.getProperty(prop);
        return (v == null || v.isBlank()) ? def : v.trim();
    }

    private static String required(String prop, String env) {
        String v = get(prop, env, null);
        if (v == null) {
            throw new IllegalStateException(
                    "Isn't specified " + prop + ". Add the secret to the CI " + env +
                            ", locally add the key to the local.properties.");
        }
        return v;
    }

    public static String demoUserPassword() { return required("demo.user.password", "DEMO_USER_PASSWORD"); }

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
