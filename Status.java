package helpdesk.model;

import java.util.Collections;
import java.util.List;

/**
 * Ticket workflow.
 * Open -> Assigned -> In Progress -> (Pending <-> In Progress) -> Resolved -> Closed
 * Resolved tickets may be reopened (back to In Progress). Open/Assigned tickets may be Cancelled.
 */
public enum Status {
    OPEN("Open"), ASSIGNED("Assigned"), IN_PROGRESS("In Progress"), PENDING("Pending"),
    RESOLVED("Resolved"), CLOSED("Closed"), CANCELLED("Cancelled");

    private final String label;

    Status(String label) { this.label = label; }

    /** The statuses a ticket in this status is allowed to move to. */
    public List<Status> allowedNext() {
        switch (this) {
            case OPEN:        return List.of(ASSIGNED, CANCELLED);
            case ASSIGNED:    return List.of(IN_PROGRESS, CANCELLED);
            case IN_PROGRESS: return List.of(PENDING, RESOLVED);
            case PENDING:     return List.of(IN_PROGRESS);
            case RESOLVED:    return List.of(CLOSED, IN_PROGRESS);
            default:          return Collections.emptyList();
        }
    }

    public boolean canMoveTo(Status next) { return allowedNext().contains(next); }

    /** Active = still being worked on (counts toward technician workload and SLA). */
    public boolean isActive() {
        return this == OPEN || this == ASSIGNED || this == IN_PROGRESS || this == PENDING;
    }

    @Override
    public String toString() { return label; }
}
