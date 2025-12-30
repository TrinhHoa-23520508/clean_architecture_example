package vn.uit.cleanarchitecture.application.usecases;

import vn.uit.cleanarchitecture.application.dto.TaskResponse;
import vn.uit.cleanarchitecture.application.ports.TaskRepository;
import vn.uit.cleanarchitecture.domain.entities.Task;
import vn.uit.cleanarchitecture.domain.valueobjects.TaskStatus;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Use Case: Get Tasks by Status
 * Single Responsibility: Only retrieves tasks filtered by status
 */
public class GetTasksByStatus {
    private final TaskRepository taskRepository;

    public GetTasksByStatus(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /**
     * Execute the use case
     * @param statusString Status to filter by (or null for all tasks)
     * @return List of TaskResponse
     */
    public List<TaskResponse> execute(String statusString) {
        List<Task> tasks;

        if (statusString == null || statusString.trim().isEmpty()) {
            // Get all tasks
            tasks = taskRepository.findAll();
        } else {
            // Parse and validate status
            TaskStatus status = TaskStatus.fromString(statusString);
            tasks = taskRepository.findByStatus(status);
        }

        // Convert to DTOs
        return tasks.stream()
                .map(TaskResponse::fromDomain)
                .collect(Collectors.toList());
    }

    /**
     * Get all tasks (convenience method)
     */
    public List<TaskResponse> executeAll() {
        return execute(null);
    }
}

