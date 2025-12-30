package vn.uit.cleanarchitecture.domain.valueobjects;

/**
 * Value Object representing Task Status
 * Enum ensures only valid statuses are possible
 */
public enum TaskStatus {
    TODO("TODO"),
    DOING("DOING"),
    DONE("DONE");

    private final String value;

    TaskStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    /**
     * Business rule: Check if transition to new status is allowed
     * Rule: Cannot go from DONE back to TODO
     */
    public boolean canTransitionTo(TaskStatus newStatus) {
        if (this == DONE && newStatus == TODO) {
            return false;
        }
        return true;
    }

    public static TaskStatus fromString(String value) {
        for (TaskStatus status : TaskStatus.values()) {
            if (status.value.equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid task status: " + value);
    }
}

