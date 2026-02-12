package module_1;

public class UnsafeCounter implements Counter{

    private long counter = 0;

    @Override
    public void inc() {
        counter++;
    }

    @Override
    public long value() {
        return counter;
    }
}
