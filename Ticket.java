package helpdesk.model;

import java.time.LocalDateTime;

/** A support ticket. All fields are private; changes go through methods that keep the record consistent. */
public class Ticket {
    private final String id;
    private String requesterName;
    private String department;
    private String contact;
    private String title;
    private String description;
    private Category category;
    private Priority priority;
    private Status status;
    private String technicianId;      // null when unassigned
    private boolean onSite;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt; // null until resolved
    private String notes;             // running log of resolution / progress notes

    /** Creates a brand-new ticket (status Open, unassigned). */
    public Ticket(String id, String requesterName, String department, String contact, String title,
                  String description, Category category, Priority priority, boolean onSite,
                  LocalDateTime createdAt) {
        this(id, requesterName, department, contact, title, description, category, priority,
                Status.OPEN, null, onSite, createdAt, createdAt, null, "");
    }

    /** Full constructor, used when loading from the database or building sample data. */
    public Ticket(String id, String requesterName, String department, String contact, String title,
                  String description, Category category, Priority priority, Status status,
                  String technicianId, boolean onSite, LocalDateTime createdAt,
                  LocalDateTime updatedAt, LocalDateTime resolvedAt, String notes) {
        this.id = id;
        this.requesterName = requesterName;
        this.department = department;
        this.contact = contact;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.status = status;
        this.technicianId = technicianId;
        this.onSite = onSite;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.resolvedAt = resolvedAt;
        this.notes = notes == null ? "" : notes;
    }

    // ---- getters ----
    public String getId() { return id; }
    public String getRequesterName() { return requesterName; }
    public String getDepartment() { return department; }
    public String getContact() { return contact; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public Priority getPriority() { return priority; }
    public Status getStatus() { return status; }
    public String getTechnicianId() { return technicianId; }
    public boolean isOnSite() { return onSite; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public String getNotes() { return notes; }

    // ---- behaviour ----
    /** Target resolution time based on priority. */
    public LocalDateTime getDueAt() { return createdAt.plusHours(priority.getSlaHours()); }

    /** A ticket is overdue if it is still active after its due time. */
    public boolean isOverdue(LocalDateTime now) { return status.isActive() && now.isAfter(getDueAt()); }

    public void updateDetails(String requesterName, String department, String contact, String title,
                              String description, Category category, Priority priority, boolean onSite) {
        this.requesterName = requesterName;
        this.department = department;
        this.contact = contact;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.onSite = onSite;
        touch();
    }

    public void assignTo(String technicianId) {
        this.technicianId = technicianId;
        touch();
    }

    public void setStatus(Status newStatus) {
        this.status = newStatus;
        if (newStatus == Status.RESOLVED) {
            this.resolvedAt = LocalDateTime.now();
        } else if (newStatus == Status.IN_PROGRESS) {
            this.resolvedAt = null; // reopened
        }
        touch();
    }

    public void appendNote(String text) {
        String line = "[" + LocalDateTime.now().toString().substring(0, 16).replace('T', ' ') + "] " + text;
        notes = notes.isEmpty() ? line : notes + "\n" + line;
        touch();
    }

    private void touch() { updatedAt = LocalDateTime.now(); }
}
