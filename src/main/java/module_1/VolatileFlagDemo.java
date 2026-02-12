package module_1;

import utils.Logger;

public class VolatileFlagDemo {

    private volatile boolean running;
    private Thread thread;

    public void start() {
        running = true;

        thread = new Thread(() -> {
            long iterations = 0;

            while (running) {
                iterations++;

                if (iterations % 5_000_000 == 0) {
                    Logger.log("still working... iterations=%d", iterations);
                }
            }

            Logger.log("worker saw running=false -> stopping. iterations=%d", iterations);
        }, "hard-worker");

        thread.start();
    }

    public void stop() {
        running = false;
    }

    public Thread getThread() {
        return thread;
    }
}
