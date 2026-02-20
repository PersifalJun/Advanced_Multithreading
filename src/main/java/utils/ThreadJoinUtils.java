package utils;

import static java.util.Objects.nonNull;

public class ThreadJoinUtils {

    public static void safeJoin(Thread thread){

        try{
            if(nonNull(thread)){
                thread.join();
            }
        }
        catch(InterruptedException ex){
            Thread.currentThread().interrupt();
        }
        catch (Exception ignored) {}
    }

    public static void safeJoin(Thread... threads) {
        if (threads == null) {
            return;
        }
        for (Thread t : threads) {
            safeJoin(t);
        }
    }
}
