package com.codurance.training.tasks.domain;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryTaskRepository implements TaskRepository {
    private final Map<ProjectName, Project> projects = new LinkedHashMap<>();
    private long lastId = 0;

    @Override
    public void saveProject(Project project) {
        projects.put(project.name(), project);
    }

    @Override
    public Optional<Project> findProject(ProjectName name) {
        return Optional.ofNullable(projects.get(name));
    }

    @Override
    public List<Project> allProjects() {
        return new ArrayList<>(projects.values());
    }

    @Override
    public Optional<Task> findTask(TaskId id) {
        for (Project project : projects.values()) {
            Optional<Task> found = project.findTask(id);
            if (found.isPresent()) {
                return found;
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean existsTask(TaskId id) {
        return findTask(id).isPresent();
    }

    @Override
    public boolean deleteTask(TaskId id) {
        for (Project project : projects.values()) {
            if (project.removeTask(id)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public TaskId nextGeneratedId() {
        TaskId candidate;
        do {
            candidate = TaskId.fromSequence(++lastId);
        } while (existsTask(candidate));
        return candidate;
    }
}