package vn.uit.cleanarchitecture.infrastructure.repositories;

import vn.uit.cleanarchitecture.application.ports.TaskRepository;
import vn.uit.cleanarchitecture.domain.entities.Task;
import vn.uit.cleanarchitecture.domain.valueobjects.TaskId;
import vn.uit.cleanarchitecture.domain.valueobjects.TaskStatus;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-Memory Implementation of TaskRepository
 * Infrastructure layer - can use any technology (Map, DB, File, etc.)
 * Implements the port defined in Application layer
 */
public class InMemoryTaskRepository implements TaskRepository {

    // Thread-safe storage
    private final Map<TaskId, Task> storage = new ConcurrentHashMap<>();

    @Override
    public void save(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null");
        }
        storage.put(task.getId(), task);
    }

    @Override
    public Optional<Task> findById(TaskId id) {
        if (id == null) {
            throw new IllegalArgumentException("TaskId cannot be null");
        }
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Task> findByStatus(TaskStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("TaskStatus cannot be null");
        }

        return storage.values().stream()
                .filter(task -> task.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public List<Task> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void delete(TaskId id) {
        if (id == null) {
            throw new IllegalArgumentException("TaskId cannot be null");
        }
        storage.remove(id);
    }

    @Override
    public boolean exists(TaskId id) {
        if (id == null) {
            throw new IllegalArgumentException("TaskId cannot be null");
        }
        return storage.containsKey(id);
    }

    /**
     * Utility method for testing - clear all data
     */
    public void clear() {
        storage.clear();
    }

    /**
     * Get count of tasks (useful for testing)
     */
    public int count() {
        return storage.size();
    }
}

