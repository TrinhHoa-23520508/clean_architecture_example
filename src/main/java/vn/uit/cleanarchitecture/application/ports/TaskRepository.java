package vn.uit.cleanarchitecture.application.ports;

import vn.uit.cleanarchitecture.domain.entities.Task;
import vn.uit.cleanarchitecture.domain.valueobjects.TaskId;
import vn.uit.cleanarchitecture.domain.valueobjects.TaskStatus;

import java.util.List;
import java.util.Optional;

/**
 * Repository Port (Interface) in Application Layer
 * Defines what operations the application needs
 * Infrastructure layer will implement this
 */
public interface TaskRepository {

    /**
     * Save or update a task
     */
    void save(Task task);

    /**
     * Find task by ID
     */
    Optional<Task> findById(TaskId id);

    /**
     * Find all tasks by status
     */
    List<Task> findByStatus(TaskStatus status);

    /**
     * Find all tasks
     */
    List<Task> findAll();

    /**
     * Delete task by ID
     */
    void delete(TaskId id);

    /**
     * Check if task exists
     */
    boolean exists(TaskId id);
}

