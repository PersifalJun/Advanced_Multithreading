package module_2.deadLock_simulator;

import utils.Logger;
import utils.ThreadSleepUtil;

public class WrongLockableResourceProcessor implements LockableResourceProcessor {

    @Override
    public void processResources(LockableResource r1, LockableResource r2) throws InterruptedException {

        synchronized (r1.getMonitor()) {
            Logger.log("Got first monitor");
            ThreadSleepUtil.safeSleepWithoutThrow(100);
            synchronized (r2.getMonitor()) {
                Logger.log("Got second monitor");
                ThreadSleepUtil.safeSleepWithoutThrow(100);
            }
        }
    }
}
