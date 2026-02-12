package module_2.counter_suite;

public class UnsafeCounter implements Counter {

    private int acc = 0;

    @Override
    public void increment() {
        acc++;
    }

    @Override
    public void incrementBy(long delta) {
        acc+=delta;
    }

    @Override
    public long getCount() {
        return this.acc;
    }
}
