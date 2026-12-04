package com.codurance.training.tasks.infrastructure;

import com.codurance.training.tasks.domain.Project;
import com.codurance.training.tasks.domain.Task;
import com.codurance.training.tasks.domain.TaskRepository;
import com.codurance.training.tasks.domain.TaskView;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

public final class DateTaskView implements TaskView {
    @Override
    public void render(TaskRepository repository, PrintWriter out) {
        List<Task> allTasks = new ArrayList<>();
        for (Project project : repository.allProjects()) {
            allTasks.addAll(project.tasks());
        }
        allTasks.sort(Task::compareByCreationDate);
        for (Task task : allTasks) {
            out.printf("[%s] [%c] %s: %s%n",
                    task.creationDate().format(),
                    (task.isCompleted() ? 'x' : ' '),
                    task.id().format(),
                    task.description().format());
        }
    }
}