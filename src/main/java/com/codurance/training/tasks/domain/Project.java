package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class Project {
    private final ProjectName name;
    private final List<Task> tasks = new ArrayList<>();

    public Project(ProjectName name) {
        this.name = name;
    }

    public ProjectName name() {
        return name;
    }

    public void addTask(Task task) {
        tasks.add(task);
    }

    public Optional<Task> findTask(TaskId id) {
        return tasks.stream().filter(t -> t.hasId(id)).findFirst();
    }

    public boolean removeTask(TaskId id) {
        return tasks.removeIf(t -> t.hasId(id));
    }

    public List<Task> tasks() {
        return Collections.unmodifiableList(tasks);
    }
}