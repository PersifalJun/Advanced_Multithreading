package module_3;

import utils.Logger;

public record StoryResult(
        long taskId,
        String finalText
) {
    public static StoryResult of(
            long taskId,
            String text
    ) {
        if (taskId <= 0 || text == null || text.isBlank()) {
            throw new IllegalArgumentException("Invalid result");
        }
        Logger.log("Final version of story with task id: %d is ready",taskId);
        return new StoryResult(taskId, text);
    }
}