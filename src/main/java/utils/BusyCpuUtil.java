package utils;

import java.security.SecureRandom;

public final class BusyCpuUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private BusyCpuUtil(){

    }

    public static void spinOnCpuMillis(long ms){
        long end = System.nanoTime() + ms * 1_000_000L;
        long acc = 0;
        while(System.nanoTime() < end){
            acc+= (acc * 31 + 7);
        }
        if(acc == 42) System.out.println("");
    }

    public static void spinOnCpuMillisWithJitter(long ms){
        if(ms <= 0) return;
        long jitter = RANDOM.nextLong(ms/2);
        if(RANDOM.nextBoolean()) jitter *=-1;
        spinOnCpuMillis(ms + jitter);
    }
}
