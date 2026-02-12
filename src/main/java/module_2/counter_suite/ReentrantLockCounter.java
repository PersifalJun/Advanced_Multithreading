package module_2.counter_suite;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class ReentrantLockCounter implements Counter {

    private final static Lock lock = new ReentrantLock(false);
    private int acc = 0;

    @Override
    public void increment() {
        lock.lock();
        try{
            acc++;
        }
        finally{
            lock.unlock();
        }

    }

    @Override
    public void incrementBy(long delta) {
        lock.lock();
        try{
            acc+=delta;
        }
        finally{
            lock.unlock();
        }
    }

    @Override
    public long getCount() {
        return this.acc;
    }
}
