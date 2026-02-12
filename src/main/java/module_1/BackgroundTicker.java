package module_1;

import utils.Logger;
import utils.ThreadSleepUtil;

public class BackgroundTicker {

    public static Thread startDaemon(
            String name,
            int periodMillis
    ){
        Thread thread = new Thread(
                ()->{
                    while(true){
                        Logger.log("Thread: %s with state: %s made tick!",
                                Thread.currentThread().getName(),
                                Thread.currentThread().getState()
                        );
                        ThreadSleepUtil.safeSleepWithoutThrow(periodMillis);
                    }
                }
                ,name);
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

}
