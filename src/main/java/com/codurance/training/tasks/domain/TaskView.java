package com.codurance.training.tasks.domain;

import java.io.PrintWriter;

public interface TaskView {
    void render(TaskRepository repository, PrintWriter out);
}