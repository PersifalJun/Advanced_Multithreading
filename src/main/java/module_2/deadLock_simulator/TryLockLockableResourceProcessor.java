package module_2.deadLock_simulator;

import utils.Logger;
import utils.ThreadSleepUtil;

import java.util.concurrent.TimeUnit;

public class TryLockLockableResourceProcessor implements LockableResourceProcessor {

    private static final long pauseBetweenLocksMs = 100;
    private static final long tryLockTimeoutMs = 200;
    private static final long backoffMs = 20;

    @Override
    public void processResources(
            LockableResource r1,
            LockableResource r2
    ) {

        var firstLock = r1.getLock();
        var secondLock = r2.getLock();

        while (true) {
            try {
                if (!firstLock.tryLock(tryLockTimeoutMs, TimeUnit.MILLISECONDS)) {
                    Logger.log("First lock wasn't taken");
                    ThreadSleepUtil.safeSleepWithoutThrow(backoffMs);
                    continue;
                }
                if (!secondLock.tryLock(tryLockTimeoutMs, TimeUnit.MILLISECONDS)) {
                    Logger.log("Second lock wasn't taken");
                    firstLock.unlock();
                    ThreadSleepUtil.safeSleepWithoutThrow(backoffMs);
                    continue;
                }
                ThreadSleepUtil.safeSleepWithoutThrow(pauseBetweenLocksMs);
                Logger.log(" Both locks was got");
                return;
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            } finally {
                if (secondLock.isHeldByCurrentThread()) {
                    secondLock.unlock();
                }
                if (firstLock.isHeldByCurrentThread()) {
                    firstLock.unlock();
                }
            }
        }
    }
}
