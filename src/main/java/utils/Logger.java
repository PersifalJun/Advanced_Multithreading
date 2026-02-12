package utils;

import static java.util.Objects.isNull;

public final class Logger {

    private Logger(){

    }

    public static void log(
            String messageBeforeFormat,
            Object... args
    ){
        String message = isNull(args) || args.length == 0
                ? messageBeforeFormat
                : String.format(messageBeforeFormat,args);

        Thread currentThread = Thread.currentThread();
        String logFormat = "[%tT.%1$tL][thread:%s] %s%n";

        System.out.printf(
                logFormat,
                System.currentTimeMillis(),
                currentThread.getName(),
                message
        );
    }

}
