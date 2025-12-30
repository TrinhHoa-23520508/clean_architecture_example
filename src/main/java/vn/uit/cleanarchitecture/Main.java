package vn.uit.cleanarchitecture;

import vn.uit.cleanarchitecture.application.ports.TaskRepository;
import vn.uit.cleanarchitecture.application.usecases.CreateTask;
import vn.uit.cleanarchitecture.application.usecases.DeleteTask;
import vn.uit.cleanarchitecture.application.usecases.GetTasksByStatus;
import vn.uit.cleanarchitecture.application.usecases.UpdateTaskStatus;
import vn.uit.cleanarchitecture.infrastructure.repositories.InMemoryTaskRepository;
import vn.uit.cleanarchitecture.presentation.console.ConsoleApp;
import vn.uit.cleanarchitecture.presentation.controllers.TaskController;

/**
 * Main Application Entry Point
 * Responsible for:
 * 1. Dependency Injection (Manual DI - could use Spring/Guice in real project)
 * 2. Wiring all layers together
 * 3. Starting the application
 *
 * This is the ONLY place where all layers meet
 */
public class Main {
    public static void main(String[] args) {

        // Infrastructure Layer: Create repository implementation
        TaskRepository taskRepository = new InMemoryTaskRepository();

        // Application Layer: Create use cases with injected repository
        CreateTask createTask = new CreateTask(taskRepository);
        UpdateTaskStatus updateTaskStatus = new UpdateTaskStatus(taskRepository);
        GetTasksByStatus getTasksByStatus = new GetTasksByStatus(taskRepository);
        DeleteTask deleteTask = new DeleteTask(taskRepository);

        // Presentation Layer: Create controller with injected use cases
        TaskController taskController = new TaskController(
            createTask,
            updateTaskStatus,
            getTasksByStatus,
            deleteTask
        );

        // Create and start console application
        ConsoleApp consoleApp = new ConsoleApp(taskController);

        consoleApp.start();
    }
}

