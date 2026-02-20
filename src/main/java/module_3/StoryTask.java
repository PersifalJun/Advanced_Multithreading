package module_3;

import utils.Logger;

public record StoryTask(
        long id,
        String author,
        String title
) {
    public static StoryTask of(
            long id,
            String author,
            String title
    ){
        if(id <= 0 || author == null || author.isBlank() || title == null){
            throw new IllegalArgumentException("Invalid task");
        }
        Logger.log("Story task with task id: %d has begun",id);
        return new StoryTask(id, author, title);
    }

}
