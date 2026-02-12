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
}
