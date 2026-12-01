// Enum = a fixed set of values. Each value has a label (field).
public enum Status {
    PROPOSED("Proposed"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    private String label;

    Status(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    // Which status changes are allowed? (enhanced switch)
    public boolean canMoveTo(Status next) {
        return switch (this) {
            case PROPOSED -> next == IN_PROGRESS || next == CANCELLED;
            case IN_PROGRESS -> next == COMPLETED || next == CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
    }

    public boolean isClosed() {
        return this == COMPLETED || this == CANCELLED;
    }
}
