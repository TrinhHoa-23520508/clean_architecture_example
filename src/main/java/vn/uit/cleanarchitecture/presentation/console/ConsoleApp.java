package vn.uit.cleanarchitecture.presentation.console;

import vn.uit.cleanarchitecture.application.dto.TaskResponse;
import vn.uit.cleanarchitecture.presentation.controllers.TaskController;
import vn.uit.cleanarchitecture.presentation.dto.HttpCreateTaskRequest;
import vn.uit.cleanarchitecture.presentation.dto.HttpUpdateTaskStatusRequest;

import java.util.List;
import java.util.Scanner;

/**
 * Console Application - Interactive UI for Task Management
 * Presentation Layer - Communicates with Controller
 */
public class ConsoleApp {
    private final TaskController taskController;
    private final Scanner scanner;

    public ConsoleApp(TaskController taskController) {
        this.taskController = taskController;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("╔════════════════════════════════════════════════╗");
        System.out.println("║   PERSONAL TASK MANAGER - Clean Architecture  ║");
        System.out.println("╚════════════════════════════════════════════════╝");
        System.out.println();

        boolean running = true;
        while (running) {
            displayMenu();
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        createTask();
                        break;
                    case "2":
                        updateTaskStatus();
                        break;
                    case "3":
                        viewTasksByStatus();
                        break;
                    case "4":
                        viewAllTasks();
                        break;
                    case "5":
                        deleteTask();
                        break;
                    case "0":
                        running = false;
                        System.out.println("\n✓ Goodbye! Task Manager closed.");
                        break;
                    default:
                        System.out.println("\n✗ Invalid choice. Please try again.\n");
                }
            } catch (Exception e) {
                System.out.println("\n✗ Error: " + e.getMessage() + "\n");
            }
        }

        scanner.close();
    }

    private void displayMenu() {
        System.out.println("┌────────────────────────────────────────────────┐");
        System.out.println("│                   MAIN MENU                    │");
        System.out.println("├────────────────────────────────────────────────┤");
        System.out.println("│  1. Create New Task                            │");
        System.out.println("│  2. Update Task Status                         │");
        System.out.println("│  3. View Tasks by Status                       │");
        System.out.println("│  4. View All Tasks                             │");
        System.out.println("│  5. Delete Task                                │");
        System.out.println("│  0. Exit                                       │");
        System.out.println("└────────────────────────────────────────────────┘");
        System.out.print("Enter your choice: ");
    }

    private void createTask() {
        System.out.println("\n=== CREATE NEW TASK ===");

        System.out.print("Enter title: ");
        String title = scanner.nextLine().trim();

        System.out.print("Enter description: ");
        String description = scanner.nextLine().trim();

        HttpCreateTaskRequest request = new HttpCreateTaskRequest(title, description);
        TaskResponse response = taskController.createTask(request);

        System.out.println("\n✓ Task created successfully!");
        displayTask(response);
        System.out.println();
    }

    private void updateTaskStatus() {
        System.out.println("\n=== UPDATE TASK STATUS ===");

        System.out.print("Enter task ID: ");
        String taskId = scanner.nextLine().trim();

        System.out.println("Available statuses: TODO, DOING, DONE");
        System.out.print("Enter new status: ");
        String status = scanner.nextLine().trim().toUpperCase();

        HttpUpdateTaskStatusRequest request = new HttpUpdateTaskStatusRequest(status);
        TaskResponse response = taskController.updateTaskStatus(taskId, request);

        System.out.println("\n✓ Task status updated successfully!");
        displayTask(response);
        System.out.println();
    }

    private void viewTasksByStatus() {
        System.out.println("\n=== VIEW TASKS BY STATUS ===");
        System.out.println("Available statuses: TODO, DOING, DONE");
        System.out.print("Enter status: ");
        String status = scanner.nextLine().trim().toUpperCase();

        List<TaskResponse> tasks = taskController.getTasksByStatus(status);

        if (tasks.isEmpty()) {
            System.out.println("\nNo tasks found with status: " + status);
        } else {
            System.out.println("\nFound " + tasks.size() + " task(s) with status " + status + ":");
            System.out.println("─────────────────────────────────────────────────");
            tasks.forEach(this::displayTask);
        }
        System.out.println();
    }

    private void viewAllTasks() {
        System.out.println("\n=== ALL TASKS ===");
        List<TaskResponse> tasks = taskController.getAllTasks();

        if (tasks.isEmpty()) {
            System.out.println("\nNo tasks found. Create your first task!");
        } else {
            System.out.println("\nTotal: " + tasks.size() + " task(s)");
            System.out.println("─────────────────────────────────────────────────");
            tasks.forEach(this::displayTask);
        }
        System.out.println();
    }

    private void deleteTask() {
        System.out.println("\n=== DELETE TASK ===");

        System.out.print("Enter task ID: ");
        String taskId = scanner.nextLine().trim();

        System.out.print("Are you sure? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();

        if (confirm.equals("yes") || confirm.equals("y")) {
            taskController.deleteTask(taskId);
            System.out.println("\n✓ Task deleted successfully!\n");
        } else {
            System.out.println("\n✗ Delete cancelled.\n");
        }
    }

    private void displayTask(TaskResponse task) {
        System.out.println("  ID: " + task.getId());
        System.out.println("  Title: " + task.getTitle());
        System.out.println("  Description: " + (task.getDescription() == null || task.getDescription().isEmpty()
                ? "(no description)" : task.getDescription()));
        System.out.println("  Status: " + task.getStatus());
        System.out.println("  Created: " + task.getCreatedAt());
        System.out.println("  Updated: " + task.getUpdatedAt());
        System.out.println();
    }
}

