package com.codurance.training.tasks.infrastructure;

import com.codurance.training.tasks.domain.Project;
import com.codurance.training.tasks.domain.Task;
import com.codurance.training.tasks.domain.TaskRepository;
import com.codurance.training.tasks.domain.TaskView;
import java.io.PrintWriter;

public final class ProjectTaskView implements TaskView {
    @Override
    public void render(TaskRepository repository, PrintWriter out) {
        for (Project project : repository.allProjects()) {
            out.println(project.name().format());
            for (Task task : project.tasks()) {
                out.printf("    [%c] %s: %s%n",
                        (task.isCompleted() ? 'x' : ' '),
                        task.id().format(),
                        task.description().format());
            }
            out.println();
        }
    }
}
