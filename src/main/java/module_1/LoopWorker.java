package module_1;

import utils.Logger;
import utils.ThreadSleepUtil;

import java.util.concurrent.ThreadLocalRandom;

public class LoopWorker {

    private final Thread thread;

    public LoopWorker(String name) {
        this.thread = new Thread(this::runLoop, name);
    }

    public void start() {
        thread.start();
    }

    public void stopAsync() {
        thread.interrupt();
    }

    public Thread getThread() {
        return this.thread;
    }

    private void runLoop() {
        int counter = 0;
        while (true) {
            if (Thread.currentThread().isInterrupted()) {
                Logger.log("Incrementing counter was interrupted. Counter = %d", counter);
                break;
            }
            counter++;
            Logger.log("Counter = %d, state = %s",
                    counter,
                    Thread.currentThread().getState()
            );

            long sleepMs = ThreadLocalRandom.current().nextInt(200, 301);
            try {
                ThreadSleepUtil.sleep(sleepMs);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                Logger.log("InterruptedException caught -> exit. Counter=%d", counter);
                break;
            }
        }
        Logger.log("Worker finished. final counter=%d", counter);
    }
}
