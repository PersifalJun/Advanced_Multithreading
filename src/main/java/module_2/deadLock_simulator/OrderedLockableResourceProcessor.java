package module_2.deadLock_simulator;

import utils.Logger;
import utils.ThreadSleepUtil;

public class OrderedLockableResourceProcessor implements LockableResourceProcessor {
    @Override
    public void processResources(LockableResource r1, LockableResource r2) throws InterruptedException {


        var firstMonitor = r1.getId() < r2.getId() ? r1.getMonitor() : r2.getMonitor();
        var secondMonitor = firstMonitor == r1.getMonitor() ? r2.getMonitor() : r1.getMonitor();

        synchronized (firstMonitor) {
            Logger.log("Got first monitor");
            ThreadSleepUtil.safeSleepWithoutThrow(10);
            synchronized (secondMonitor) {
                Logger.log("Got second monitor");
                ThreadSleepUtil.safeSleepWithoutThrow(10);
            }
        }

    }
}
