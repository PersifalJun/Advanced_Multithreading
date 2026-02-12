package module_2.counter_suite;

import utils.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public final class CounterLoad {

    public static void runLoad(Counter counter, int threadsCount, int iterationsPerThread) {
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threadsCount);

        long expected = (long) threadsCount * iterationsPerThread;

        List<Thread> threads = new ArrayList<>();

        Logger.log("Counter before increasing: %d", counter.getCount());
        for (int i = 0; i < threadsCount; i++) {
            threads.add(new Thread(
                    () -> {
                        try{
                            startGate.await();
                            for (int j = 0; j < iterationsPerThread; j++) {
                                counter.increment();
                            }
                        }catch(InterruptedException ex){
                            Thread.currentThread().interrupt();
                        }
                        finally{
                            doneGate.countDown();
                        }

                    }
            ));
        }
        long startNanos = System.nanoTime();
        threads.forEach(Thread::start);

        try{
            startGate.countDown();
            Logger.log("Waiting all threads");
            doneGate.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        long endMs = (System.nanoTime() - startNanos) / 1_000_000;
        Logger.log("Thread: %s, counter name: %s, expected: %d, actual: %d, timeMs = %d",
                Thread.currentThread().getName(),
                counter.getClass().getSimpleName(),
                expected,
                counter.getCount(),
                endMs
        );
    }
}
