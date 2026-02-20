package module_3;

import utils.ThreadSleepUtil;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class StoryStorage {

    private final ConcurrentHashMap<Long, StoryResult> storage = new ConcurrentHashMap<>();
    private final int saveTimeMillis;

    public StoryStorage(int saveTimeMillis) {
        if (saveTimeMillis <= 0) {
            throw new IllegalArgumentException("saveTimeMillis must be > 0");
        }
        this.saveTimeMillis = saveTimeMillis;
    }

    public void save(
            StoryResult result
    ) {
        if (result == null) {
            throw new IllegalArgumentException("result cannot be null");
        }
        ThreadSleepUtil.safeSleepWithoutThrow(saveTimeMillis);
        storage.put(result.taskId(), result);
    }

    public Optional<StoryResult> get(
            long taskId
    ) {
        return Optional.ofNullable(storage.get(taskId));
    }

    public int size() {
        return storage.size();
    }

    public Map<Long, StoryResult> snapshot() {  // немодифицируемая копия
        return Map.copyOf(storage);

    }

    public void clear() {
        storage.clear();
    }
}