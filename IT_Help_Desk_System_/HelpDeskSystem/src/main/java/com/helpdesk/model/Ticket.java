package com.helpdesk.model;

import java.sql.Timestamp;

public class Ticket {
    private int ticketId;
    private String requesterName;
    private String issueDescription;
    private String category;
    private String priority;
    private String technician;
    private String status;
    private String resolutionNotes;
    private Timestamp createdAt;

    public Ticket(int ticketId, String requesterName, String issueDescription, String category,
                  String priority, String technician, String status, String resolutionNotes, Timestamp createdAt) {
        this.ticketId = ticketId;
        this.requesterName = requesterName;
        this.issueDescription = issueDescription;
        this.category = category;
        this.priority = priority;
        this.technician = technician;
        this.status = status;
        this.resolutionNotes = resolutionNotes;
        this.createdAt = createdAt;
    }

    public Ticket(String requesterName, String issueDescription, String category, String priority,
                  String technician, String status, String resolutionNotes) {
        this(0, requesterName, issueDescription, category, priority, technician, status, resolutionNotes, null);
    }

    public int getTicketId() { return ticketId; }
    public String getRequesterName() { return requesterName; }
    public String getIssueDescription() { return issueDescription; }
    public String getCategory() { return category; }
    public String getPriority() { return priority; }
    public String getTechnician() { return technician; }
    public String getStatus() { return status; }
    public String getResolutionNotes() { return resolutionNotes; }
    public Timestamp getCreatedAt() { return createdAt; }

    public void setTicketId(int ticketId) { this.ticketId = ticketId; }
    public void setRequesterName(String requesterName) { this.requesterName = requesterName; }
    public void setIssueDescription(String issueDescription) { this.issueDescription = issueDescription; }
    public void setCategory(String category) { this.category = category; }
    public void setPriority(String priority) { this.priority = priority; }
    public void setTechnician(String technician) { this.technician = technician; }
    public void setStatus(String status) { this.status = status; }
    public void setResolutionNotes(String resolutionNotes) { this.resolutionNotes = resolutionNotes; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
