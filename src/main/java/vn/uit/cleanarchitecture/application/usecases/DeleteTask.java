package vn.uit.cleanarchitecture.application.usecases;

import vn.uit.cleanarchitecture.application.ports.TaskRepository;
import vn.uit.cleanarchitecture.domain.valueobjects.TaskId;

/**
 * Use Case: Delete Task
 * Single Responsibility: Only handles task deletion
 */
public class DeleteTask {
    private final TaskRepository taskRepository;

    public DeleteTask(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /**
     * Execute the use case
     * @param taskIdString ID of task to delete
     */
    public void execute(String taskIdString) {
        // Validation
        if (taskIdString == null || taskIdString.trim().isEmpty()) {
            throw new IllegalArgumentException("Task ID cannot be null or empty");
        }

        // Parse value object
        TaskId taskId = TaskId.of(taskIdString);

        // Check if task exists
        if (!taskRepository.exists(taskId)) {
            throw new TaskNotFoundException("Task not found: " + taskId);
        }

        // Delete task
        taskRepository.delete(taskId);
    }

    /**
     * Custom exception for task not found
     */
    public static class TaskNotFoundException extends RuntimeException {
        public TaskNotFoundException(String message) {
            super(message);
        }
    }
}

