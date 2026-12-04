package com.codurance.training.tasks.infrastructure;

import com.codurance.training.tasks.domain.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class TaskConsole {
    private static final String QUIT = "quit";

    private final TaskRepository repository;
    private final BufferedReader in;
    private final PrintWriter out;
    private final Clock clock;
    private final Map<String, TaskView> views = new HashMap<>();

    public TaskConsole(TaskRepository repository, BufferedReader in, PrintWriter out, Clock clock) {
        this.repository = repository;
        this.in = in;
        this.out = out;
        this.clock = clock;
        this.views.put("project", new ProjectTaskView());
        this.views.put("date", new DateTaskView());
        this.views.put("deadline", new DeadlineTaskView());
    }

    public void run() {
        while (true) {
            out.print("> ");
            out.flush();
            String command;
            try {
                command = in.readLine();
                if (command == null) {
                    break;
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (command.equals(QUIT)) {
                break;
            }
            execute(command);
        }
    }

    private void execute(String commandLine) {
        String[] commandRest = commandLine.split(" ", 2);
        String command = commandRest[0];
        switch (command) {
            case "view":
                view(commandRest.length > 1 ? commandRest[1] : "");
                break;
            case "add":
                add(commandRest[1]);
                break;
            case "check":
                setDone(commandRest[1], true);
                break;
            case "uncheck":
                setDone(commandRest[1], false);
                break;
            case "deadline":
                assignDeadline(commandRest[1]);
                break;
            case "today":
                showToday();
                break;
            case "delete":
                deleteTask(commandRest[1]);
                break;
            case "help":
                help();
                break;
            default:
                error(command);
                break;
        }
    }

    private void view(String argument) {
        if (!argument.startsWith("by ")) {
            error("view " + argument);
            return;
        }
        String criteria = argument.substring(3).trim();
        TaskView view = views.get(criteria);
        if (view == null) {
            error("view " + argument);
            return;
        }
        view.render(repository, out);
    }

    private void add(String commandLine) {
        String[] subcommandRest = commandLine.split(" ", 2);
        String subcommand = subcommandRest[0];
        if (subcommand.equals("project")) {
            repository.saveProject(new Project(new ProjectName(subcommandRest[1])));
        } else if (subcommand.equals("task")) {
            addTask(subcommandRest[1]);
        }
    }

    private void addTask(String arguments) {
        String[] projectAndRest = arguments.split(" ", 2);
        ProjectName projectName = new ProjectName(projectAndRest[0]);
        Optional<Project> projectOpt = repository.findProject(projectName);
        if (projectOpt.isEmpty()) {
            out.printf("Could not find a project with the name \"%s\".", projectName.format());
            out.println();
            return;
        }

        String rest = projectAndRest[1];
        TaskId taskId;
        TaskDescription description;

        if (rest.startsWith("#")) {
            String[] idAndDesc = rest.split(" ", 2);
            if (idAndDesc.length < 2) {
                out.println("Invalid task ID: must be alphanumeric with no spaces or special characters.");
                return;
            }
            try {
                taskId = new TaskId(idAndDesc[0].substring(1));
            } catch (IllegalArgumentException e) {
                out.println(e.getMessage());
                return;
            }
            if (repository.existsTask(taskId)) {
                out.printf("Task ID \"%s\" already exists.%n", taskId.format());
                return;
            }
            description = new TaskDescription(idAndDesc[1]);
        } else {
            taskId = repository.nextGeneratedId();
            description = new TaskDescription(rest);
        }

        Task task = new Task(taskId, description, new CreationDate(LocalDate.now(clock)));
        projectOpt.get().addTask(task);
    }

    private void setDone(String idString, boolean done) {
        TaskId id;
        try {
            id = new TaskId(idString.trim());
        } catch (IllegalArgumentException e) {
            out.printf("Could not find a task with an ID of %s.%n", idString);
            return;
        }
        Optional<Task> task = repository.findTask(id);
        if (task.isEmpty()) {
            out.printf("Could not find a task with an ID of %s.%n", id.format());
            return;
        }
        if (done) {
            task.get().markDone();
        } else {
            task.get().markUndone();
        }
    }

    private void assignDeadline(String arguments) {
        String[] parts = arguments.split(" ", 2);
        if (parts.length < 2) {
            error("deadline");
            return;
        }
        try {
            TaskId id = new TaskId(parts[0].trim());
            Deadline deadline = Deadline.parse(parts[1].trim());
            Optional<Task> task = repository.findTask(id);
            if (task.isEmpty()) {
                out.printf("Could not find a task with an ID of %s.%n", id.format());
                return;
            }
            task.get().assignDeadline(deadline);
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
        }
    }

    private void showToday() {
        LocalDate today = LocalDate.now(clock);
        for (Project project : repository.allProjects()) {
            for (Task task : project.tasks()) {
                if (task.isPendingAndDueOn(today)) {
                    out.printf("    [ ] %s: %s%n", task.id().format(), task.description().format());
                }
            }
        }
    }

    private void deleteTask(String idString) {
        try {
            TaskId id = new TaskId(idString.trim());
            if (!repository.deleteTask(id)) {
                out.printf("Could not find a task with an ID of %s.%n", id.format());
            }
        } catch (IllegalArgumentException e) {
            out.printf("Could not find a task with an ID of %s.%n", idString);
        }
    }

    private void help() {
        out.println("Commands:");
        out.println("  view by project");
        out.println("  view by date");
        out.println("  view by deadline");
        out.println("  add project <project name>");
        out.println("  add task <project name> [#<custom ID>] <task description>");
        out.println("  check <task ID>");
        out.println("  uncheck <task ID>");
        out.println("  deadline <task ID> <yyyy-MM-dd>");
        out.println("  today");
        out.println("  delete <task ID>");
        out.println();
    }

    private void error(String command) {
        out.printf("I don't know what the command \"%s\" is.", command);
        out.println();
    }
}
