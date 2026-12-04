package com.codurance.training.tasks.domain;

import java.util.Objects;

public final class TaskDescription {
    private final String value;

    public TaskDescription(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Task description cannot be empty.");
        }
        this.value = value;
    }

    public String format() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TaskDescription)) return false;
        TaskDescription that = (TaskDescription) o;
        return Objects.equals(value, that.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }
}