package module_2.counter_suite;

import utils.Logger;
import utils.ThreadSleepUtil;


public class CountersLoadTesting {

    private static final int threads = 32;
    private  static final int itersPerThread = 1_000_000;

    public static void main(String[] args) {

        Counter unsafeCounter = new UnsafeCounter();
        Counter synchronizedCounter = new SynchronizedCounter();
        Counter reentrantLockCounter = new ReentrantLockCounter();
        Counter atomicCounter = new AtomicCounter();
        Counter longAdderCounter = new LongAdderCounter();

        CounterLoad.runLoad(unsafeCounter,threads,itersPerThread);
        System.out.println("-".repeat(50));
        CounterLoad.runLoad(synchronizedCounter,threads,itersPerThread);
        System.out.println("-".repeat(50));
        CounterLoad.runLoad(reentrantLockCounter,threads,itersPerThread);
        System.out.println("-".repeat(50));
        CounterLoad.runLoad(atomicCounter,threads,itersPerThread);
        System.out.println("-".repeat(50));
        CounterLoad.runLoad(longAdderCounter,threads,itersPerThread);


    }


}
