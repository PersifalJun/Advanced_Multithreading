package module_2.counter_suite;

public class SynchronizedCounter implements Counter {

    private int acc = 0;
    private final static Object lock = new Object();

    @Override
    public void increment() {
        synchronized(lock){
            acc++;
        }
    }

    @Override
    public void incrementBy(long delta) {
        synchronized(lock){
            acc+=delta;
        }
    }

    @Override
    public long getCount() {
        return this.acc;
    }
}
