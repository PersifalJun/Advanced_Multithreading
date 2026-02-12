package module_1;

import utils.Logger;
import utils.ThreadJoinUtils;
import utils.ThreadSleepUtil;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class StartVsRunDemo {

    public static void main(String[] args) {

        logMain("MAIN start");

        Logger.log("Run Demo");
        runDemo();
        System.out.println("-".repeat(50));
        Logger.log("Start Demo");
        startDemo();

        System.out.println();
        System.out.println("-".repeat(50));

        Logger.log("LoopWorker is executed");
        LoopWorker loopWorker = new LoopWorker("worker-1");
        Logger.log("Thread: %s, state: %s",
                loopWorker.getThread().getName(),
                loopWorker.getThread().getState()
        );
        loopWorker.start();

        new Thread(() -> {
            ThreadSleepUtil.safeSleepWithoutThrow(2000);
            loopWorker.stopAsync();
        }).start();

        ThreadJoinUtils.safeJoin(loopWorker.getThread());

        System.out.println();
        System.out.println("-".repeat(50));

        BackgroundTicker.startDaemon("ticker1", 200);
        BackgroundTicker.startDaemon("ticker2", 200);
        BackgroundTicker.startDaemon("ticker3", 200);

        Thread user1 = new Thread(() -> ThreadSleepUtil.safeSleepWithoutThrow(1200), "user-1");
        Thread user2 = new Thread(() -> ThreadSleepUtil.safeSleepWithoutThrow(1800), "user-2");

        user1.start();
        user2.start();

        ThreadJoinUtils.safeJoin(user1);
        ThreadJoinUtils.safeJoin(user2);

        Logger.log("All user threads finished -> JVM will exit, daemon will be killed automatically");

        System.out.println();
        System.out.println("-".repeat(50));

        VolatileFlagDemo volatileFlagDemo = new VolatileFlagDemo();
        volatileFlagDemo.start();

        ThreadSleepUtil.safeSleepWithoutThrow(1000);
        Logger.log("main requested stop()");
        volatileFlagDemo.stop();

        ThreadJoinUtils.safeJoin(volatileFlagDemo.getThread());
        Logger.log("volatile demo finished");

        System.out.println();
        System.out.println("-".repeat(50));

        UnsafeCounter unsafeCounter = new UnsafeCounter();
        SynchronizedCounter synchronizedCounter = new  SynchronizedCounter();

        MutexCounterDemo mutexCounterDemo = new MutexCounterDemo();
        mutexCounterDemo.runRace(unsafeCounter,8,100_000);
        mutexCounterDemo.runRace(synchronizedCounter,8,100_000);


        logMain("MAIN ended");


    }

    private static void runDemo() {
        List<Thread> threadList = createThreads();
        Logger.log("Before running threads");
        logStates(threadList);
        threadList.forEach(Thread::run);
        Logger.log("After running threads");
        logStates(threadList);

    }

    private static void startDemo() {
        List<Thread> threadList = createThreads();
        Logger.log("Before starting threads");
        logStates(threadList);

        threadList.forEach(Thread::start);
        Logger.log("Just after start()");
        logStates(threadList);

        ThreadSleepUtil.safeSleepWithoutThrow(15);
        Logger.log("While tasks probably sleeping");
        logStates(threadList);

        threadList.forEach(ThreadJoinUtils::safeJoin);
        Logger.log("Threads finished");
        logStates(threadList);
    }

    private static List<Thread> createThreads() {

        Thread threadForFirstTask = new Thread(new FirstTask());
        threadForFirstTask.setName("first_task_thread");

        Thread threadForSecondTask = new Thread(
                new SecondTask(),
                "second_task_thread"
        );
        Thread threadForThirdTask = new Thread(
                () -> doSomeWork("ThirdTask(lambda)"),
                "third_task_thread"
        );

        return List.of(threadForFirstTask, threadForSecondTask, threadForThirdTask);
    }

    public static class FirstTask extends Thread {

        @Override
        public void run() {
            doSomeWork("FirstTask(extends Thread)");
        }
    }

    public static class SecondTask implements Runnable {

        @Override
        public void run() {
            doSomeWork("SecondTask(implements Runnable)");
        }
    }

    private static void doSomeWork(String taskName) {

        Logger.log("%s | before sleep, thread name: %s, thread state: %s",
                taskName,
                Thread.currentThread().getName(),
                Thread.currentThread().getState()
        );
        int ms = ThreadLocalRandom.current().nextInt(10, 81);
        ThreadSleepUtil.safeSleepWithoutThrow(ms);

        Logger.log("%s | after sleep, thread name: %s, thread state: %s",
                taskName,
                Thread.currentThread().getName(),
                Thread.currentThread().getState()
        );
    }


    private static void logMain(String message) {
        Logger.log("%s | thread name: %s, thread state: %s",
                message,
                Thread.currentThread().getName(),
                Thread.currentThread().getState()
        );
    }

    private static void logStates(List<Thread> threads) {
        for (Thread thread : threads) {
            Logger.log("thread name: %s, thread state: %s",
                    thread.getName(),
                    thread.getState()
            );
        }
    }
}
