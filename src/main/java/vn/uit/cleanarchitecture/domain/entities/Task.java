package vn.uit.cleanarchitecture.domain.entities;

import vn.uit.cleanarchitecture.domain.valueobjects.TaskId;
import vn.uit.cleanarchitecture.domain.valueobjects.TaskStatus;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain Entity: Task
 * Contains business rules and validation
 * Pure domain object - NO framework dependencies (no @Entity, @Table, etc.)
 */
public class Task {
    private final TaskId id;
    private String title;
    private String description;
    private TaskStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Private constructor to enforce factory methods
    private Task(TaskId id, String title, String description, TaskStatus status, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = createdAt;
    }

    /**
     * Factory method to create a new Task
     * Enforces business rules at creation
     */
    public static Task create(String title, String description) {
        validateTitle(title);
        return new Task(
                TaskId.generate(),
                title,
                description,
                TaskStatus.TODO,
                LocalDateTime.now()
        );
    }

    /**
     * Factory method to reconstruct Task from repository
     */
    public static Task reconstruct(TaskId id, String title, String description,
                                   TaskStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        Task task = new Task(id, title, description, status, createdAt);
        task.updatedAt = updatedAt;
        return task;
    }

    /**
     * Business Rule: Update status with validation
     * Cannot transition from DONE to TODO
     */
    public void updateStatus(TaskStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }

        if (!this.status.canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                String.format("Cannot transition from %s to %s", this.status, newStatus)
            );
        }

        this.status = newStatus;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Business Rule: Update task details
     */
    public void updateDetails(String title, String description) {
        validateTitle(title);
        this.title = title;
        this.description = description;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * Business Rule: Title cannot be null or empty
     */
    private static void validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Task title cannot be null or empty");
        }
    }

    // Getters only - encapsulation
    public TaskId getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return Objects.equals(id, task.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", status=" + status +
                ", createdAt=" + createdAt +
                '}';
    }
}

