package module_2.counter_suite;

import java.util.concurrent.atomic.LongAdder;

public class LongAdderCounter implements Counter {

    private final LongAdder acc = new LongAdder();

    @Override
    public void increment() {
        acc.increment();
    }

    @Override
    public void incrementBy(long delta) {
        acc.add(delta);
    }

    @Override
    public long getCount() {
        return this.acc.longValue();
    }
}
