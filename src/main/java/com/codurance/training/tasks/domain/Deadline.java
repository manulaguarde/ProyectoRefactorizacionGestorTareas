package com.codurance.training.tasks.domain;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Objects;

public final class Deadline implements Comparable<Deadline> {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final LocalDate date;

    public Deadline(LocalDate date) {
        this.date = Objects.requireNonNull(date, "Deadline date cannot be null");
    }

    public static Deadline parse(String rawDate) {
        try {
            return new Deadline(LocalDate.parse(rawDate, FORMATTER));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Expected yyyy-MM-dd.");
        }
    }

    public boolean isToday(LocalDate referenceDate) {
        return date.equals(referenceDate);
    }

    public String format() {
        return date.format(FORMATTER);
    }

    @Override
    public int compareTo(Deadline other) {
        return this.date.compareTo(other.date);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Deadline)) return false;
        Deadline deadline = (Deadline) o;
        return Objects.equals(date, deadline.date);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date);
    }
}