package vn.uit.cleanarchitecture.presentation.dto;

/**
 * HTTP/Console Request DTO for creating task
 * Presentation layer DTO (can be different from application DTO)
 */
public class HttpCreateTaskRequest {
    private String title;
    private String description;

    public HttpCreateTaskRequest() {
    }

    public HttpCreateTaskRequest(String title, String description) {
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

