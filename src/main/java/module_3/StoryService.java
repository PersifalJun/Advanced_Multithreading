package module_3;

import module_2.counter_suite.AtomicCounter;
import utils.BusyCpuUtil;
import utils.Logger;
import utils.ThreadSleepUtil;

import java.util.concurrent.atomic.AtomicInteger;


public final class StoryService {

    private final int fetchDraftMs;
    private final int editTextMs;
    private final int finalizeMs;
    private final double chanceOfEditingError;
    private AtomicInteger exceptionCounter = new AtomicInteger(0);

    public StoryService(
            int fetchDraftMs,
            int editTextMs,
            int finalizeMs,
            double chanceOfEditingError
    ) {
        if (fetchDraftMs < 0 || editTextMs < 0 || finalizeMs < 0 ||
                chanceOfEditingError <= 0 || chanceOfEditingError > 1) {
            throw new IllegalArgumentException();
        }
        this.fetchDraftMs = fetchDraftMs;
        this.editTextMs = editTextMs;
        this.finalizeMs = finalizeMs;
        this.chanceOfEditingError = chanceOfEditingError;

    }

    // Имитация внешнего I/O (блокирующая задержка): вернёт "draft"
    public String fetchDraft(
            StoryTask task
    ) {
        ThreadSleepUtil.safeSleepWithoutThrow(fetchDraftMs);
        Logger.log("Story task draft with task id: %d has done",task.id());
        return "draft for task: " + task.title();
    }

    // Имитация CPU (busy‑loop); с заданной вероятностью бросает исключение
    public String editText(
            String draft
    ) {

        if (Math.random() < chanceOfEditingError) {
            exceptionCounter.incrementAndGet();
            throw new RuntimeException("editing error");
        }
        BusyCpuUtil.spinOnCpuMillis(editTextMs);

        return "%s was edited".formatted(draft);
    }

    // Имитация I/O + формирование StoryResult
    public StoryResult finalizeStory(
            StoryTask task,
            String editedText
    ) {
        ThreadSleepUtil.safeSleepWithoutThrow(finalizeMs);
        return StoryResult.of(task.id(), editedText);
    }

    public int getExceptionCounter() {
        return exceptionCounter.get();
    }

    public void setZeroValueForExceptionCounter(){
        this.exceptionCounter = new AtomicInteger(0);
    }
}
