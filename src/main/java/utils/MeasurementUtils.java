package utils;

import java.util.function.Supplier;
public final class MeasurementUtils {
    private MeasurementUtils() {}

    public static <T> T measure(String taskName, Supplier<T> task) {
        long startNanos = System.nanoTime();
        try {
            return task.get();
        } catch (Exception e) {
            Logger.error("Exception in task-name: %s message:", taskName,
                    e.getMessage());
            throw e;
        } finally {
            long endNanos = System.nanoTime();
            long timeElapsedMs = (endNanos - startNanos) / 1_000_000;
            Logger.info("Time: task-name: %s time: %sms", taskName,
                    timeElapsedMs);
        }
    }
    public static void measure(String taskName, Runnable task) {
        long startNanos = System.nanoTime();
        try {
            task.run();
        } catch (Exception e) {
            Logger.error("Exception in task-name: %s message: %s", taskName,
                    e.getMessage());
            throw e;
        } finally {
            long endNanos = System.nanoTime();
            long timeElapsedMs = (endNanos - startNanos) / 1_000_000;
            Logger.info("Time: task-name: %s time: %sms", taskName,
                    timeElapsedMs);
        }
    }
}