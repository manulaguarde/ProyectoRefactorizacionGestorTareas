package com.codurance.training.tasks;

import com.codurance.training.tasks.domain.InMemoryTaskRepository;
import com.codurance.training.tasks.infrastructure.TaskConsole;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.time.Clock;

public final class TaskList {
    private final TaskConsole console;

    public static void main(String[] args) {
        new TaskList().run();
    }

    public TaskList() {
        this(new BufferedReader(new InputStreamReader(System.in)), new PrintWriter(System.out), Clock.systemDefaultZone());
    }

    public TaskList(BufferedReader reader, PrintWriter writer) {
        this(reader, writer, Clock.systemDefaultZone());
    }

    public TaskList(BufferedReader reader, PrintWriter writer, Clock clock) {
        this.console = new TaskConsole(new InMemoryTaskRepository(), reader, writer, clock);
    }

    public void run() {
        console.run();
    }
}