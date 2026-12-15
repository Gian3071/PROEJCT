package helpdesk.service;

import helpdesk.data.Database;
import helpdesk.model.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Business logic of the help desk. Owns the ArrayLists and keeps the database in sync. No GUI code here. */
public class TicketManager {
    public static final int MAX_ACTIVE_PER_TECH = 5;
    private static final String NAME_PATTERN = "[A-Z][a-z]+( [A-Z][a-z]+)*";
    private static final String TITLE_PATTERN = "([A-Z][a-z]+|\\d+)( ([A-Z][a-z]+|\\d+))*";

    private final ArrayList<Ticket> tickets = new ArrayList<>();
    private final ArrayList<Technician> technicians = new ArrayList<>();
    private final Database db; // may be null (memory-only mode)

    private interface DbAction { void run(Database d) throws SQLException; }

    public TicketManager(Database db) { this.db = db; }

    private void persist(DbAction action) throws ValidationException {
        if (db == null) return;
        try { action.run(db); }
        catch (SQLException e) { throw new ValidationException("Database error: " + e.getMessage()); }
    }

    public void loadFromDatabase() throws ValidationException {
        if (db == null) return;
        try {
            technicians.addAll(db.loadTechnicians());
            tickets.addAll(db.loadTickets());
        } catch (SQLException e) {
            throw new ValidationException("Could not load records: " + e.getMessage());
        }
    }

    // =================== lookups ===================
    public List<Ticket> getTickets() { return new ArrayList<>(tickets); }
    public List<Technician> getTechnicians() { return new ArrayList<>(technicians); }

    public Ticket findTicket(String id) throws ValidationException {
        for (Ticket t : tickets) if (t.getId().equals(id)) return t;
        throw new ValidationException("Ticket " + id + " was not found.");
    }

    public Technician findTechnician(String id) {
        if (id == null) return null;
        for (Technician t : technicians) if (t.getId().equals(id)) return t;
        return null;
    }

    public String technicianName(String id) {
        Technician t = findTechnician(id);
        return t == null ? "-" : t.getName();
    }

    // =================== tickets ===================
    public Ticket createTicket(String requester, String dept, String contact, String title, String desc,
                               Category cat, Priority pri, boolean onSite) throws ValidationException {
        validateTicket(requester, dept, contact, title, desc, cat, pri);
        checkDuplicate(null, requester, title);
        Ticket t = new Ticket(nextTicketId(), requester.trim(), dept.trim(), contact.trim(), title.trim(),
                desc.trim(), cat, pri, onSite, LocalDateTime.now());
        persist(d -> d.insertTicket(t));
        tickets.add(t);
        return t;
    }

    /** Adds a fully-built ticket (sample data). Skips IDs that already exist. */
    public void importTicket(Ticket t) throws ValidationException {
        for (Ticket x : tickets) if (x.getId().equals(t.getId())) return;
        persist(d -> d.insertTicket(t));
        tickets.add(t);
    }

    public void updateTicket(String id, String requester, String dept, String contact, String title, String desc,
                             Category cat, Priority pri, boolean onSite) throws ValidationException {
        Ticket t = findTicket(id);
        if (!t.getStatus().isActive())
            throw new ValidationException("Ticket " + id + " is " + t.getStatus() + " and can no longer be edited.");
        validateTicket(requester, dept, contact, title, desc, cat, pri);
        checkDuplicate(id, requester, title);
        t.updateDetails(requester.trim(), dept.trim(), contact.trim(), title.trim(), desc.trim(), cat, pri, onSite);
        persist(d -> d.updateTicket(t));
    }

    public void assignTechnician(String ticketId, String techId) throws ValidationException {
        Ticket t = findTicket(ticketId);
        if (!t.getStatus().isActive())
            throw new ValidationException("A " + t.getStatus() + " ticket cannot be assigned.");
        Technician tech = findTechnician(techId);
        if (tech == null) throw new ValidationException("Please select a technician.");
        if (!tech.isActive()) throw new ValidationException(tech.getName() + " is not active.");
        if (tech.getSpecialty() != t.getCategory())
        throw new ValidationException(tech.getName() + " specializes in " + tech.getSpecialty()
                + ". This ticket is " + t.getCategory()
                + ". Please choose a technician whose specialty matches the ticket category.");
        if (tech.getId().equals(t.getTechnicianId()))
            throw new ValidationException("Ticket " + ticketId + " is already assigned to " + tech.getName() + ".");
        if (activeCountFor(techId) >= MAX_ACTIVE_PER_TECH)
            throw new ValidationException(tech.getName() + " already has " + MAX_ACTIVE_PER_TECH
                    + " active tickets. Choose another technician.");
        t.assignTo(techId);
        t.appendNote("Assigned to " + tech.getName() + ".");
        if (t.getStatus() == Status.OPEN) t.setStatus(Status.ASSIGNED);
        persist(d -> d.updateTicket(t));
    }

    public void changeStatus(String ticketId, Status next, String note) throws ValidationException {
        Ticket t = findTicket(ticketId);
        Status cur = t.getStatus();
        if (next == null) throw new ValidationException("Please choose the new status.");
        if (!cur.canMoveTo(next)) {
            String allowed = cur.allowedNext().isEmpty() ? "none (final status)" : cur.allowedNext().toString();
            throw new ValidationException("Invalid change: " + cur + " -> " + next + ". Allowed next status: " + allowed);
        }
        boolean needsNote = next == Status.PENDING || next == Status.RESOLVED
                || (cur == Status.RESOLVED && next == Status.IN_PROGRESS);
        String clean = note == null ? "" : note.trim();
        if (needsNote && clean.length() < 5)
            throw new ValidationException("Please enter a note (at least 5 characters): the reason for "
                    + next + " / the resolution details.");
        t.setStatus(next);
        t.appendNote("Status changed from " + cur + " to " + next + (clean.isEmpty() ? "." : ": " + clean));
        persist(d -> d.updateTicket(t));
    }

    public void cancelTicket(String ticketId, String reason) throws ValidationException {
        Ticket t = findTicket(ticketId);
        if (t.getStatus() != Status.OPEN && t.getStatus() != Status.ASSIGNED)
            throw new ValidationException("Only Open or Assigned tickets can be cancelled (this one is " + t.getStatus() + ").");
        if (reason == null || reason.trim().length() < 5)
            throw new ValidationException("Please enter the reason for cancelling in the Notes box.");
        changeStatus(ticketId, Status.CANCELLED, reason);
    }

    public void deleteTicket(String ticketId) throws ValidationException {
        Ticket t = findTicket(ticketId);
        if (t.getStatus() != Status.OPEN && t.getStatus() != Status.CANCELLED)
            throw new ValidationException("Ticket " + ticketId + " is " + t.getStatus()
                    + ". Only Open or Cancelled tickets can be deleted; worked tickets are kept as records.");
        persist(d -> d.deleteTicket(ticketId));
        tickets.remove(t);
    }

    // =================== technicians ===================
    public Technician addTechnician(String id, String name, Category spec, boolean active) throws ValidationException {
        String tid = id == null ? "" : id.trim().toUpperCase();
        if (!tid.matches("TECH-\\d{2,3}"))
            throw new ValidationException("Technician ID must look like TECH-01 (TECH- plus 2-3 digits).");
        if (findTechnician(tid) != null) throw new ValidationException("Technician ID " + tid + " already exists.");
        validateTechnician(name, spec);
        Technician t = new Technician(tid, name.trim(), spec, active);
        persist(d -> d.insertTechnician(t));
        technicians.add(t);
        return t;
    }

    public void updateTechnician(String id, String name, Category spec, boolean active) throws ValidationException {
        Technician t = findTechnician(id);
        if (t == null) throw new ValidationException("Technician " + id + " was not found.");
        validateTechnician(name, spec);
        if (!active && activeCountFor(id) > 0)
            throw new ValidationException(t.getName() + " still has " + activeCountFor(id)
                    + " active ticket(s). Reassign or finish them before deactivating.");
        t.setName(name.trim());
        t.setSpecialty(spec);
        t.setActive(active);
        persist(d -> d.updateTechnician(t));
    }

    public void deleteTechnician(String id) throws ValidationException {
        Technician t = findTechnician(id);
        if (t == null) throw new ValidationException("Technician " + id + " was not found.");
        if (totalCountFor(id) > 0)
            throw new ValidationException(t.getName() + " is linked to " + totalCountFor(id)
                    + " ticket(s) and cannot be deleted. Mark the technician inactive instead.");
        persist(d -> d.deleteTechnician(id));
        technicians.remove(t);
    }

    // =================== search / counts ===================
    public List<Ticket> search(String text, Status status, Priority priority, Category category,
                               LocalDate from, LocalDate to, boolean overdueOnly) {
        String q = text == null ? "" : text.trim().toLowerCase();
        LocalDateTime now = LocalDateTime.now();
        List<Ticket> result = new ArrayList<>();
        for (Ticket t : tickets) {
            if (status != null && t.getStatus() != status) continue;
            if (priority != null && t.getPriority() != priority) continue;
            if (category != null && t.getCategory() != category) continue;
            if (from != null && t.getCreatedAt().toLocalDate().isBefore(from)) continue;
            if (to != null && t.getCreatedAt().toLocalDate().isAfter(to)) continue;
            if (overdueOnly && !t.isOverdue(now)) continue;
            if (!q.isEmpty()) {
                String hay = (t.getId() + " " + t.getTitle() + " " + t.getRequesterName() + " " + t.getDepartment()
                        + " " + t.getDescription() + " " + technicianName(t.getTechnicianId())).toLowerCase();
                if (!hay.contains(q)) continue;
            }
            result.add(t);
        }
        result.sort(Comparator.comparing(Ticket::getPriority).reversed().thenComparing(Ticket::getCreatedAt));
        return result;
    }

    public List<Ticket> ticketsWithStatus(Status... statuses) {
        List<Ticket> out = new ArrayList<>();
        for (Ticket t : tickets)
            for (Status s : statuses) if (t.getStatus() == s) { out.add(t); break; }
        out.sort(Comparator.comparing(Ticket::getPriority).reversed().thenComparing(Ticket::getCreatedAt));
        return out;
    }

    public int countStatus(Status s) {
        int n = 0;
        for (Ticket t : tickets) if (t.getStatus() == s) n++;
        return n;
    }

    public int countOverdue() {
        int n = 0;
        LocalDateTime now = LocalDateTime.now();
        for (Ticket t : tickets) if (t.isOverdue(now)) n++;
        return n;
    }

    public int activeCountFor(String techId) {
        int n = 0;
        for (Ticket t : tickets) if (techId.equals(t.getTechnicianId()) && t.getStatus().isActive()) n++;
        return n;
    }

    public int totalCountFor(String techId) {
        int n = 0;
        for (Ticket t : tickets) if (techId.equals(t.getTechnicianId())) n++;
        return n;
    }

    // =================== validation helpers ===================
    private String nextTicketId() {
        int max = 0;
        for (Ticket t : tickets) {
            try { max = Math.max(max, Integer.parseInt(t.getId().substring(4))); }
            catch (NumberFormatException ignored) { }
        }
        return String.format("TKT-%04d", max + 1);
    }

    private void checkDuplicate(String ignoreId, String requester, String title) throws ValidationException {
        for (Ticket t : tickets) {
            if (t.getId().equals(ignoreId) || !t.getStatus().isActive()) continue;
            if (t.getRequesterName().equalsIgnoreCase(requester.trim()) && t.getTitle().equalsIgnoreCase(title.trim()))
                throw new ValidationException("Duplicate: " + t.getId() + " (" + t.getStatus()
                        + ") already has the same requester and title.");
        }
    }

    private void validateTicket(String requester, String dept, String contact, String title, String desc,
                                Category cat, Priority pri) throws ValidationException {
        if (isBlank(requester)) throw new ValidationException("Requester name is required.");
        if (requester.trim().length() > 60) throw new ValidationException("Requester name is too long (max 60).");
        if (!requester.trim().matches(NAME_PATTERN))
            throw new ValidationException("Please write the requester's name in formal format: one capital letter per name, letters only (example: Franco Antonio).");
        if (!Departments.isValid(dept)) throw new ValidationException("Please choose a department from the list.");
        if (isBlank(contact)) throw new ValidationException("Contact number is required.");
        String c = contact.trim();
        if (!c.matches("09\\d{9}|[A-Za-z0-9._%+-]+@(gmail\\.com|yahoo\\.com|([A-Za-z0-9-]+\\.)*edu(\\.ph)?)"))
            throw new ValidationException("Contact must be an 11-digit number starting with 09 (example: 09171234567) or a Gmail address (example: name@gmail.com).");
        if (isBlank(title) || title.trim().length() < 5) throw new ValidationException("Issue title must be at least 5 characters.");
        if (title.trim().length() > 80) throw new ValidationException("Issue title is too long (max 80).");
        if (!title.trim().matches(TITLE_PATTERN))
            throw new ValidationException("Please write the issue title with a capital letter on every word, letters and numbers only (example: Projector Has No Display).");
        if (isBlank(desc) || desc.trim().length() < 10)
            throw new ValidationException("Please describe the problem (at least 10 characters).");
        if (cat == null) throw new ValidationException("Please choose a category.");
        if (pri == null) throw new ValidationException("Please choose a priority.");
    }

    private void validateTechnician(String name, Category spec) throws ValidationException {
        if (isBlank(name) || name.trim().length() < 2) throw new ValidationException("Technician name is required (min 2 characters).");
        if (!name.trim().matches(NAME_PATTERN))
            throw new ValidationException("Please write the technician's name in formal format: one capital letter per name, letters only (example: Angel Burger).");
        if (spec == null) throw new ValidationException("Please choose a specialty.");
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}
