package module_1;

public class SynchronizedCounter implements Counter{

    private long counter = 0;
    private final Object mutex = new Object();

    @Override
    public void inc() {
        synchronized(mutex){
            counter++;
        }
    }

    @Override
    public long value() {
        return counter;
    }
}
