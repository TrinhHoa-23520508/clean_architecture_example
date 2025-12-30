package vn.uit.cleanarchitecture.presentation.controllers;

import vn.uit.cleanarchitecture.application.dto.CreateTaskRequest;
import vn.uit.cleanarchitecture.application.dto.TaskResponse;
import vn.uit.cleanarchitecture.application.dto.UpdateTaskStatusRequest;
import vn.uit.cleanarchitecture.application.usecases.CreateTask;
import vn.uit.cleanarchitecture.application.usecases.DeleteTask;
import vn.uit.cleanarchitecture.application.usecases.GetTasksByStatus;
import vn.uit.cleanarchitecture.application.usecases.UpdateTaskStatus;
import vn.uit.cleanarchitecture.presentation.dto.HttpCreateTaskRequest;
import vn.uit.cleanarchitecture.presentation.dto.HttpUpdateTaskStatusRequest;

import java.util.List;

/**
 * Task Controller - Presentation Layer
 * Thin controller - NO business logic
 * Only responsibilities:
 * 1. Receive requests
 * 2. Map DTOs
 * 3. Call use cases
 * 4. Return responses
 */
public class TaskController {
    private final CreateTask createTask;
    private final UpdateTaskStatus updateTaskStatus;
    private final GetTasksByStatus getTasksByStatus;
    private final DeleteTask deleteTask;

    // Dependency Injection via constructor
    public TaskController(CreateTask createTask,
                         UpdateTaskStatus updateTaskStatus,
                         GetTasksByStatus getTasksByStatus,
                         DeleteTask deleteTask) {
        this.createTask = createTask;
        this.updateTaskStatus = updateTaskStatus;
        this.getTasksByStatus = getTasksByStatus;
        this.deleteTask = deleteTask;
    }

    /**
     * Create a new task
     */
    public TaskResponse createTask(HttpCreateTaskRequest httpRequest) {
        // Map HTTP DTO to Application DTO
        CreateTaskRequest request = new CreateTaskRequest(
            httpRequest.getTitle(),
            httpRequest.getDescription()
        );

        // Call use case
        return createTask.execute(request);
    }

    /**
     * Update task status
     */
    public TaskResponse updateTaskStatus(String taskId, HttpUpdateTaskStatusRequest httpRequest) {
        // Map HTTP DTO to Application DTO
        UpdateTaskStatusRequest request = new UpdateTaskStatusRequest(
            taskId,
            httpRequest.getStatus()
        );

        // Call use case
        return updateTaskStatus.execute(request);
    }

    /**
     * Get tasks by status
     */
    public List<TaskResponse> getTasksByStatus(String status) {
        // Call use case
        return getTasksByStatus.execute(status);
    }

    /**
     * Get all tasks
     */
    public List<TaskResponse> getAllTasks() {
        // Call use case
        return getTasksByStatus.executeAll();
    }

    /**
     * Delete task
     */
    public void deleteTask(String taskId) {
        // Call use case
        deleteTask.execute(taskId);
    }
}

