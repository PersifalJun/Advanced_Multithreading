package module_2.deadLock_simulator;

import java.util.concurrent.locks.ReentrantLock;

public class LockableResource {

    private final String name;
    private final int id;
    private final ReentrantLock lock = new ReentrantLock();
    private final Object monitor= new Object();

    public LockableResource(int id, String name) {
        this.name = name;
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public ReentrantLock getLock() {
        return lock;
    }

    public Object getMonitor() {
        return monitor;
    }

}
