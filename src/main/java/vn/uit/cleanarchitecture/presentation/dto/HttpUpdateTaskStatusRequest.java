package vn.uit.cleanarchitecture.presentation.dto;

/**
 * HTTP/Console Request DTO for updating task status
 */
public class HttpUpdateTaskStatusRequest {
    private String status;

    public HttpUpdateTaskStatusRequest() {
    }

    public HttpUpdateTaskStatusRequest(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

