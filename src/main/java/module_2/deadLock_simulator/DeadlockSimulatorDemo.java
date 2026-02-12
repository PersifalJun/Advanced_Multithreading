package module_2.deadLock_simulator;

import utils.ThreadJoinUtils;

public class DeadlockSimulatorDemo {

    private static final int iterations = 1000;

    public static void main(String[] args) {
        LockableResource rA = new LockableResource(1, "A");
        LockableResource rB = new LockableResource(2, "B");

        LockableResourceProcessor wrongLockableResourceProcessor = new WrongLockableResourceProcessor();
        LockableResourceProcessor orderedLockableResourceProcessor = new OrderedLockableResourceProcessor();
        LockableResourceProcessor tryLockLockableResourceProcessor = new TryLockLockableResourceProcessor();


        for (int i = 1; i <= iterations; i++) {

            var firstThread = new Thread(
                    () -> {
                        try {
//                            wrongLockableResourceProcessor.processResources(rA,rB);
//                 orderedLockableResourceProcessor.processResources(rA,rB);
                            tryLockLockableResourceProcessor.processResources(rA, rB);
                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                        }
                    }
            );

            var secondThread = new Thread(
                    () -> {
                        try {
//                            wrongLockableResourceProcessor.processResources(rB,rA);
//                 orderedLockableResourceProcessor.processResources(rB,rA);
                            tryLockLockableResourceProcessor.processResources(rB, rA);
                        } catch (InterruptedException ex) {
                            Thread.currentThread().interrupt();
                        }
                    }
            );
            firstThread.start();
            secondThread.start();
            ThreadJoinUtils.safeJoin(firstThread);
            ThreadJoinUtils.safeJoin(secondThread);
        }
    }
}
