package module_3;

import utils.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

public class StoryPipelineDemo {

    private static final int POOL_SIZE = 100;
    private static final int IO_MILLIS = 100;       // I/O-задержка на fetch/finalize/save
    private static final int CPU_MILLIS = 1;        // CPU‑нагрузка на edit
    private static final double CHANCE_OF_ERROR = 0.2;
    private static final int N = 100;

    public static void main(String[] args) {

        ExecutorService executorService = Executors.newFixedThreadPool(POOL_SIZE);

//        variant with virtual threads name
//        ThreadFactory vtFactory = Thread.ofVirtual()
//                .name("vt-", 0)  // будет vt-0, vt-1, vt-2...
//                .factory();
//        ExecutorService virtualExecutorService = Executors.newThreadPerTaskExecutor(vtFactory);

        ExecutorService virtualExecutorService = Executors.newVirtualThreadPerTaskExecutor();

        StoryService service = new StoryService(IO_MILLIS, CPU_MILLIS, IO_MILLIS, CHANCE_OF_ERROR);
        StoryStorage storage = new StoryStorage(IO_MILLIS);
        StoryTask[] tasks = new StoryTask[N];


        for (int i = 0; i < N; i++) {
            tasks[i] = StoryTask.of(i + 1, "Author " + i + 1, "Chapter" + i + 1);
        }


        testFtpVsVt(tasks, executorService, service, storage);
        System.out.println("-".repeat(50));
        testFtpVsVt(tasks, virtualExecutorService, service, storage);


    }

    private static CompletableFuture<Void> runPipeline(
            StoryService service,
            StoryTask task,
            ExecutorService executorService,
            StoryStorage storage
    ) {
        return CompletableFuture.supplyAsync(
                        () -> service.fetchDraft(task))
                .thenApply(service::editText)
                .thenApplyAsync(edited -> service.finalizeStory(task, edited), executorService)
                .thenAccept(storage::save)
                .exceptionally(
                        ex -> {
                            Logger.log("error: %s while executing task with id: %d", ex, task.id());
                            return null;
                        }
                );
    }

    private static void testFtpVsVt(
            StoryTask[] tasks,
            ExecutorService executorService,
            StoryService service,
            StoryStorage storage

    ) {
        Logger.log("Executor service: %s started working", executorService.getClass().getSimpleName());

        List<CompletableFuture<Void>> containers = new ArrayList<>();


        long startTimeNanos = System.nanoTime();

        try {
            for (int i = 0; i < N; i++) {
                containers.add(runPipeline(service, tasks[i], executorService, storage));
            }
            CompletableFuture.allOf(containers.toArray(new CompletableFuture[0])).join();

        } finally {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
                    Logger.log("Tasks did not finish in 10 seconds, forcing shutdown");
                    executorService.shutdownNow();
                }
            } catch (InterruptedException ex) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        long endMs = (System.nanoTime() - startTimeNanos) / 1_000_000L;
        Logger.log("Time: %d ms, storage size: %d, exceptionCount: %d", endMs, storage.size(), service.getExceptionCounter());

        int count = 0;
        Map<Long, StoryResult> snapshot = storage.snapshot();
        for (Map.Entry<Long, StoryResult> entry : snapshot.entrySet()) {
            count++;
            if (count <= 3) {
                Logger.log("Snapshot with key: %d, value: %s", entry.getKey(), entry.getValue());
            }
        }
        storage.clear();
        service.setZeroValueForExceptionCounter();
        Logger.log("Storage size after clearing: %d, exceptionCounter: %d", storage.size(), service.getExceptionCounter());
        Logger.log("done");
    }
}
