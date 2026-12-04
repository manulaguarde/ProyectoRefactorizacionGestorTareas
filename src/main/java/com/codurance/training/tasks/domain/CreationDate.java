package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public final class CreationDate implements Comparable<CreationDate> {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final LocalDate date;

    public CreationDate(LocalDate date) {
        this.date = Objects.requireNonNull(date);
    }

    public String format() {
        return date.format(FORMATTER);
    }

    @Override
    public int compareTo(CreationDate other) {
        return this.date.compareTo(other.date);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CreationDate)) return false;
        CreationDate that = (CreationDate) o;
        return Objects.equals(date, that.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date);
    }
}