package module_1;

import utils.Logger;
import utils.ThreadJoinUtils;

import java.util.ArrayList;
import java.util.List;

public class MutexCounterDemo {

    public void runRace(Counter counter, int threads, int itersPerThread) {

        long expected = (long) threads * itersPerThread;

        List<Thread> threadList = new ArrayList<>(threads);

        for (int i = 0; i < threads; i++) {
            Thread thread = new Thread(() -> {
                for (int j = 0; j < itersPerThread; j++) {
                    counter.inc();
                }
            }, counter.getClass().getSimpleName() + "-worker-" + (i + 1));

            threadList.add(thread);
        }

        long startNs = System.nanoTime();

        threadList.forEach(Thread::start);
        threadList.forEach(ThreadJoinUtils::safeJoin);

        long tookMs = (System.nanoTime() - startNs) / 1_000_000;

        Logger.log("%s | expected=%d actual=%d took=%dms",
                counter.getClass().getSimpleName(),
                expected,
                counter.value(),
                tookMs
        );
    }
}
