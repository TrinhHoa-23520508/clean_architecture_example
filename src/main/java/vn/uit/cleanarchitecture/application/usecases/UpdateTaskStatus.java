package vn.uit.cleanarchitecture.application.usecases;

import vn.uit.cleanarchitecture.application.dto.TaskResponse;
import vn.uit.cleanarchitecture.application.dto.UpdateTaskStatusRequest;
import vn.uit.cleanarchitecture.application.ports.TaskRepository;
import vn.uit.cleanarchitecture.domain.entities.Task;
import vn.uit.cleanarchitecture.domain.valueobjects.TaskId;
import vn.uit.cleanarchitecture.domain.valueobjects.TaskStatus;

/**
 * Use Case: Update Task Status
 * Single Responsibility: Only handles status updates
 */
public class UpdateTaskStatus {
    private final TaskRepository taskRepository;

    public UpdateTaskStatus(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /**
     * Execute the use case
     * @param request DTO containing task ID and new status
     * @return Updated TaskResponse
     */
    public TaskResponse execute(UpdateTaskStatusRequest request) {
        // Validation
        if (request == null) {
            throw new IllegalArgumentException("UpdateTaskStatusRequest cannot be null");
        }

        // Parse value objects
        TaskId taskId = TaskId.of(request.getTaskId());
        TaskStatus newStatus = TaskStatus.fromString(request.getStatus());

        // Find task
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found: " + taskId));

        // Update status (business rules enforced in entity)
        task.updateStatus(newStatus);

        // Save updated task
        taskRepository.save(task);

        // Return DTO
        return TaskResponse.fromDomain(task);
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

