package com.codurance.training.tasks.domain;

import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    void saveProject(Project project);
    Optional<Project> findProject(ProjectName name);
    List<Project> allProjects();
    Optional<Task> findTask(TaskId id);
    boolean existsTask(TaskId id);
    boolean deleteTask(TaskId id);
    TaskId nextGeneratedId();
}