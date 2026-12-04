package com.codurance.training.tasks;

import com.codurance.training.tasks.domain.*;
import java.time.LocalDate;
import org.junit.Test;

import static org.junit.Assert.*;

public final class DomainModelTest {

    @Test(expected = IllegalArgumentException.class)
    public void rejects_task_id_with_spaces() {
        new TaskId("ID 1");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejects_task_id_with_special_characters() {
        new TaskId("ID-1@");
    }

    @Test
    public void accepts_alphanumeric_task_id() {
        TaskId id = new TaskId("Task2026A");
        assertEquals("Task2026A", id.format());
    }

    @Test
    public void detects_pending_task_due_today() {
        LocalDate today = LocalDate.of(2026, 12, 4);
        Task task = new Task(new TaskId("1"), new TaskDescription("Test"), new CreationDate(today));
        task.assignDeadline(new Deadline(today));

        assertTrue(task.isPendingAndDueOn(today));
        task.markDone();
        assertFalse(task.isPendingAndDueOn(today));
    }

    @Test
    public void deletes_task_from_repository() {
        TaskRepository repo = new InMemoryTaskRepository();
        ProjectName projectName = new ProjectName("work");
        Project project = new Project(projectName);
        TaskId id = new TaskId("T1");
        project.addTask(new Task(id, new TaskDescription("Demo"), new CreationDate(LocalDate.now())));
        repo.saveProject(project);

        assertTrue(repo.deleteTask(id));
        assertFalse(repo.existsTask(id));
    }
}