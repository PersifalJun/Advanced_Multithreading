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
    private static final int N = 10;

    public static void main(String[] args) {

        ExecutorService executorService = Executors.newFixedThreadPool(POOL_SIZE);
        StoryService service = new StoryService(IO_MILLIS, CPU_MILLIS, IO_MILLIS, CHANCE_OF_ERROR);
        StoryStorage storage = new StoryStorage(IO_MILLIS);
        StoryTask[] tasks = new StoryTask[N];
        List<CompletableFuture<Void>> containers = new ArrayList<>();

        for (int i = 0; i < N; i++) {
            tasks[i] = StoryTask.of(i + 1, "Author " + i + 1, "Chapter" + i + 1);
        }

        long startTimeNanos = System.nanoTime();

        try {
            for (int i = 0; i < N; i++) {
                containers.add(runPipeline(service, tasks[i], executorService, storage));
            }
            CompletableFuture.allOf(containers.toArray(new CompletableFuture[0])).join();

        } finally {
            executorService.shutdown();
//            try{
//                if (!executorService.awaitTermination(10, TimeUnit.SECONDS)) {
//                    Logger.log("Tasks did not finish in 10 seconds, forcing shutdown");
//                    executorService.shutdownNow();
//                }
//            }catch(InterruptedException ex){
//                executorService.shutdownNow();
//                Thread.currentThread().interrupt();
//            }
//        }

            long endMs = (System.nanoTime() - startTimeNanos) / 1_000_000L;
            Logger.log("Time: %d ms, storage size: %d", endMs, storage.size());

            int count = 0;
            Map<Long, StoryResult> snapshot = storage.snapshot();
            for (Map.Entry<Long, StoryResult> entry : snapshot.entrySet()) {
                count++;
                if (count <= 3) {
                    Logger.log("Snapshot with key: %d, value: %s", entry.getKey(), entry.getValue());
                }
            }
            storage.clear();
            Logger.log("Storage size after clearing: %d", storage.size());
            Logger.log("done");
        }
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
                            Logger.log("error: %s", ex);
                            return null;
                        }
                );

    }

}
