package vn.uit.cleanarchitecture.application.usecases;

import vn.uit.cleanarchitecture.application.dto.CreateTaskRequest;
import vn.uit.cleanarchitecture.application.dto.TaskResponse;
import vn.uit.cleanarchitecture.application.ports.TaskRepository;
import vn.uit.cleanarchitecture.domain.entities.Task;

/**
 * Use Case: Create a new Task
 * Single Responsibility: Only handles task creation
 * No dependencies on frameworks or infrastructure details
 */
public class CreateTask {
    private final TaskRepository taskRepository;

    // Dependency Injection via constructor
    public CreateTask(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /**
     * Execute the use case
     * @param request DTO containing task details
     * @return TaskResponse with created task information
     */
    public TaskResponse execute(CreateTaskRequest request) {
        // Validation
        if (request == null) {
            throw new IllegalArgumentException("CreateTaskRequest cannot be null");
        }

        // Create domain entity (business rules enforced in entity)
        Task task = Task.create(request.getTitle(), request.getDescription());

        // Persist via repository port
        taskRepository.save(task);

        // Return DTO
        return TaskResponse.fromDomain(task);
    }
}

