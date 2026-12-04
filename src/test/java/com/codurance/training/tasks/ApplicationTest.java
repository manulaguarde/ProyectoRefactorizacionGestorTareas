package com.codurance.training.tasks;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.io.PrintWriter;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static java.lang.System.lineSeparator;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public final class ApplicationTest {
    public static final String PROMPT = "> ";
    private final PipedOutputStream inStream = new PipedOutputStream();
    private final PrintWriter inWriter = new PrintWriter(inStream, true);

    private final PipedInputStream outStream = new PipedInputStream();
    private final BufferedReader outReader = new BufferedReader(new InputStreamReader(outStream));

    private Thread applicationThread;

    public ApplicationTest() throws IOException {
        BufferedReader in = new BufferedReader(new InputStreamReader(new PipedInputStream(inStream)));
        PrintWriter out = new PrintWriter(new PipedOutputStream(outStream), true);
        Clock fixedClock = Clock.fixed(Instant.parse("2026-12-04T10:00:00Z"), ZoneOffset.UTC);
        TaskList taskList = new TaskList(in, out, fixedClock);
        applicationThread = new Thread(taskList::run);
    }

    @Before
    public void start_the_application() {
        applicationThread.start();
    }

    @After
    public void kill_the_application() throws InterruptedException {
        if (!stillRunning()) {
            return;
        }
        Thread.sleep(500);
        if (!stillRunning()) {
            return;
        }
        applicationThread.interrupt();
        throw new IllegalStateException("The application is still running.");
    }

    @Test(timeout = 2000)
    public void supports_all_task_management_features() throws IOException {
        execute("add project secrets");
        execute("add task secrets Eat more donuts.");
        execute("add task secrets #CUSTOM1 Destroy all humans.");

        execute("deadline 1 2026-12-04");
        execute("deadline CUSTOM1 2026-12-10");

        execute("today");
        readLines("    [ ] 1: Eat more donuts.");

        execute("check 1");
        execute("today");

        execute("view by project");
        readLines(
                "secrets",
                "    [x] 1: Eat more donuts.",
                "    [ ] CUSTOM1: Destroy all humans.",
                ""
        );

        execute("view by deadline");
        readLines(
                "[2026-12-04] [x] 1: Eat more donuts.",
                "[2026-12-10] [ ] CUSTOM1: Destroy all humans."
        );

        execute("view by date");
        readLines(
                "[2026-12-04] [x] 1: Eat more donuts.",
                "[2026-12-04] [ ] CUSTOM1: Destroy all humans."
        );

        execute("delete CUSTOM1");
        execute("view by project");
        readLines(
                "secrets",
                "    [x] 1: Eat more donuts.",
                ""
        );

        execute("quit");
    }

    @Test(timeout = 2000)
    public void handles_errors_and_invalid_ids() throws IOException {
        execute("add project work");
        execute("add task work #BAD@ID Invalid task");
        readLines("Invalid task ID: must be alphanumeric with no spaces or special characters.");

        execute("delete 99");
        readLines("Could not find a task with an ID of 99.");

        execute("unknown");
        readLines("I don't know what the command \"unknown\" is.");

        execute("quit");
    }

    private void execute(String command) throws IOException {
        read(PROMPT);
        inWriter.println(command);
    }

    private void read(String expectedOutput) throws IOException {
        int length = expectedOutput.length();
        char[] buffer = new char[length];
        outReader.read(buffer, 0, length);
        assertThat(String.valueOf(buffer), is(expectedOutput));
    }

    private void readLines(String... expectedLines) throws IOException {
        for (String line : expectedLines) {
            read(line + lineSeparator());
        }
    }

    private boolean stillRunning() {
        return applicationThread != null && applicationThread.isAlive();
    }
}