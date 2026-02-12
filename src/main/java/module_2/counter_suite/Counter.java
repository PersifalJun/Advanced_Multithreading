package module_2.counter_suite;

public interface Counter {
    void increment();
    void incrementBy(long delta);
    long getCount();
}
