package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.util.Optional;

public final class Task {
    private final TaskId id;
    private final TaskDescription description;
    private final CreationDate createdAt;
    private boolean done;
    private Deadline deadline;

    public Task(TaskId id, TaskDescription description, CreationDate createdAt) {
        this.id = id;
        this.description = description;
        this.createdAt = createdAt;
        this.done = false;
    }

    public void markDone() {
        this.done = true;
    }

    public void markUndone() {
        this.done = false;
    }

    public void assignDeadline(Deadline deadline) {
        this.deadline = deadline;
    }

    public boolean hasId(TaskId candidate) {
        return this.id.equals(candidate);
    }

    public boolean isPendingAndDueOn(LocalDate referenceDate) {
        return !done && deadline != null && deadline.isToday(referenceDate);
    }

    public boolean hasDeadline() {
        return deadline != null;
    }

    public int compareByCreationDate(Task other) {
        return this.createdAt.compareTo(other.createdAt);
    }

    public int compareByDeadline(Task other) {
        if (this.deadline == null && other.deadline == null) return 0;
        if (this.deadline == null) return 1;
        if (other.deadline == null) return -1;
        return this.deadline.compareTo(other.deadline);
    }

    public TaskId id() {
        return id;
    }

    public TaskDescription description() {
        return description;
    }

    public CreationDate creationDate() {
        return createdAt;
    }

    public Optional<Deadline> deadline() {
        return Optional.ofNullable(deadline);
    }

    public boolean isCompleted() {
        return done;
    }
}