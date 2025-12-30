package vn.uit.cleanarchitecture.application.dto;

/**
 * DTO for updating task status
 */
public class UpdateTaskStatusRequest {
    private String taskId;
    private String status;

    public UpdateTaskStatusRequest() {
    }

    public UpdateTaskStatusRequest(String taskId, String status) {
        this.taskId = taskId;
        this.status = status;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

