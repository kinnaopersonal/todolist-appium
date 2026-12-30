package tests.helpers.driver;

import java.util.Arrays;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public final class DevicePool {
    public record Device(int index, String udid) {}

    private static final BlockingQueue<Device> FREE = new LinkedBlockingQueue<>();

    static {
        String value = System.getenv("DEVICE_UDIDS");
        String[] udids = value == null || value.isBlank()
                ? new String[]{""}
                : Arrays.stream(value.split(",")).map(String::trim).toArray(String[]::new);
        for (int i = 0; i < udids.length; i++) {
            FREE.add(new Device(i, udids[i]));
        }
    }

    private DevicePool() {}

    static Device acquire() {
        try {
            return FREE.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for a device", e);
        }
    }

    static void release(Device device) {
        FREE.add(device);
    }
}
