package helpdesk.service;

import helpdesk.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.Duration;
import java.util.List;

/** Builds the text reports shown in the Reports screen. */
public class ReportGenerator {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String LINE = "=".repeat(78);
    private static final String THIN = "-".repeat(78);

    private final TicketManager mgr;

    public ReportGenerator(TicketManager mgr) { this.mgr = mgr; }

    private String header(String title, LocalDate from, LocalDate to) {
        StringBuilder sb = new StringBuilder();
        sb.append(LINE).append('\n').append("IT HELP DESK - ").append(title).append('\n');
        sb.append("Generated: ").append(LocalDateTime.now().format(FMT));
        if (from != null || to != null)
            sb.append("   Period (date reported): ").append(from == null ? "start" : from)
              .append(" to ").append(to == null ? "today" : to);
        return sb.append('\n').append(LINE).append('\n').toString();
    }

    public String fullSummary(LocalDate from, LocalDate to) {
        List<Ticket> scope = mgr.search("", null, null, null, from, to, false);
        StringBuilder sb = new StringBuilder(header("TICKET SUMMARY REPORT", from, to));
        sb.append("Total tickets: ").append(scope.size()).append("\n\nBY STATUS\n").append(THIN).append('\n');
        for (Status s : Status.values()) sb.append(String.format("  %-14s %3d%n", s, count(scope, s)));
        sb.append("\nBY PRIORITY\n").append(THIN).append('\n');
        for (Priority p : Priority.values()) {
            int n = 0;
            for (Ticket t : scope) if (t.getPriority() == p) n++;
            sb.append(String.format("  %-14s %3d   (target: %d hrs)%n", p, n, p.getSlaHours()));
        }
        sb.append("\nBY CATEGORY\n").append(THIN).append('\n');
        for (Category c : Category.values()) {
            int n = 0;
            for (Ticket t : scope) if (t.getCategory() == c) n++;
            sb.append(String.format("  %-16s %3d%n", c, n));
        }
        long totalMin = 0;
        int done = 0, overdue = 0;
        LocalDateTime now = LocalDateTime.now();
        for (Ticket t : scope) {
            if (t.getResolvedAt() != null && (t.getStatus() == Status.RESOLVED || t.getStatus() == Status.CLOSED)) {
                totalMin += Duration.between(t.getCreatedAt(), t.getResolvedAt()).toMinutes();
                done++;
            }
            if (t.isOverdue(now)) overdue++;
        }
        sb.append("\nKEY FIGURES\n").append(THIN).append('\n');
        sb.append(String.format("  Active tickets past their target time : %d%n", overdue));
        sb.append(done == 0 ? "  Average resolution time               : n/a\n"
                : String.format("  Average resolution time               : %.1f hours%n", totalMin / 60.0 / done));
        sb.append('\n').append(workload());
        return sb.toString();
    }

    public String workload() {
        StringBuilder sb = new StringBuilder("TECHNICIAN WORKLOAD\n").append(THIN).append('\n');
        sb.append(String.format("  %-9s %-22s %-16s %-7s %6s %6s%n", "ID", "Name", "Specialty", "Active?", "Active", "Total"));
        for (Technician t : mgr.getTechnicians())
            sb.append(String.format("  %-9s %-22s %-16s %-7s %6d %6d%n", t.getId(), t.getName(), t.getSpecialty(),
                    t.isActive() ? "Yes" : "No", mgr.activeCountFor(t.getId()), mgr.totalCountFor(t.getId())));
        return sb.toString();
    }

    public String workloadReport() { return header("TECHNICIAN WORKLOAD REPORT", null, null) + workload(); }

    public String openTickets() {
        return list("OPEN TICKETS (Open / Assigned / In Progress)", mgr.ticketsWithStatus(Status.OPEN, Status.ASSIGNED, Status.IN_PROGRESS), false);
    }

    public String pendingTickets() {
        return list("PENDING TICKETS (waiting on user / parts / vendor)", mgr.ticketsWithStatus(Status.PENDING), true);
    }

    public String resolvedTickets() {
        return list("RESOLVED TICKETS (Resolved / Closed)", mgr.ticketsWithStatus(Status.RESOLVED, Status.CLOSED), true);
    }

    public String overdueTickets() {
        return list("OVERDUE TICKETS (active and past target time)", mgr.search("", null, null, null, null, null, true), false);
    }

    private String list(String title, List<Ticket> tickets, boolean withNotes) {
        StringBuilder sb = new StringBuilder(header(title, null, null));
        sb.append("Count: ").append(tickets.size()).append("\n\n");
        if (tickets.isEmpty()) return sb.append("  (no tickets)\n").toString();
        for (Ticket t : tickets) {
            sb.append(String.format("%s  [%s | %s | %s]%n", t.getId(), t.getStatus(), t.getPriority(), t.getCategory()));
            sb.append("  Title      : ").append(t.getTitle()).append('\n');
            sb.append("  Requester  : ").append(t.getRequesterName()).append(" (").append(t.getDepartment()).append(")\n");
            sb.append("  Technician : ").append(mgr.technicianName(t.getTechnicianId())).append('\n');
            sb.append("  Reported   : ").append(t.getCreatedAt().format(FMT)).append("   Due: ").append(t.getDueAt().format(FMT));
            if (t.getResolvedAt() != null) sb.append("   Resolved: ").append(t.getResolvedAt().format(FMT));
            sb.append('\n');
            if (withNotes && !t.getNotes().isEmpty())
                sb.append("  Notes:\n    ").append(t.getNotes().replace("\n", "\n    ")).append('\n');
            sb.append(THIN).append('\n');
        }
        return sb.toString();
    }

    private int count(List<Ticket> list, Status s) {
        int n = 0;
        for (Ticket t : list) if (t.getStatus() == s) n++;
        return n;
    }
}
