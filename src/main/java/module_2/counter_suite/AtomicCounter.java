package module_2.counter_suite;

import java.util.concurrent.atomic.AtomicLong;

public class AtomicCounter implements Counter {

    private final AtomicLong acc = new AtomicLong(0);
    @Override
    public void increment() {
        acc.incrementAndGet();
    }

    @Override
    public void incrementBy(long delta) {
        acc.addAndGet(delta);
    }

    @Override
    public long getCount() {
        return this.acc.get();
    }
}
