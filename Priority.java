package helpdesk.model;

/** Ticket priority. Each level has a target resolution time (SLA) in hours. */
public enum Priority {
    LOW("Low", 72), MEDIUM("Medium", 24), HIGH("High", 8), CRITICAL("Critical", 4);

    private final String label;
    private final int slaHours;

    Priority(String label, int slaHours) {
        this.label = label;
        this.slaHours = slaHours;
    }

    public int getSlaHours() { return slaHours; }

    @Override
    public String toString() { return label; }

}
