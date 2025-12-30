package vn.uit.cleanarchitecture.application.dto;

/**
 * DTO for creating a new task
 * Separates external request from domain model
 */
public class CreateTaskRequest {
    private String title;
    private String description;

    public CreateTaskRequest() {
    }

    public CreateTaskRequest(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

