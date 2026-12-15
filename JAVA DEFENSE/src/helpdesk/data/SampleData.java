package helpdesk.data;

import helpdesk.model.*;
import helpdesk.service.TicketManager;
import helpdesk.service.ValidationException;
import java.time.LocalDateTime;

/** Fictional demo records (no real people). Existing IDs are skipped, so it is safe to load twice. */
public final class SampleData {
    private SampleData() { }

    public static void load(TicketManager m) throws ValidationException {
        String[][] techs = {
            {"TECH-01", "Franco Cadorna", "NETWORK"}, {"TECH-02", "Jelaine Quilaton", "SOFTWARE"},
            {"TECH-03", "Dwyane Augusto", "HARDWARE"}, {"TECH-04", "Sip Ong", "ACCOUNT_ACCESS"},
            {"TECH-05", "Hado Ken", "PRINTER"}};
        for (String[] t : techs) {
            boolean exists = m.findTechnician(t[0]) != null;
            if (!exists) m.addTechnician(t[0], t[1], Category.valueOf(t[2]), true);
        }
        LocalDateTime now = LocalDateTime.now();
        add(m, 1, "Juan Tamad", "REG - Registrar's Office", "jtamad@school.edu", "Wi-Fi keeps disconnecting", "Wi-Fi drops every few minutes in the registrar office.", Category.NETWORK, Priority.HIGH, Status.IN_PROGRESS, "TECH-01", false, now.minusHours(10), "");
        add(m, 2, "Pedro Penduko", "ACCT - Accounting Office", "09121234567", "Cannot open payroll software", "Payroll app shows error 0x80004005 on launch.", Category.SOFTWARE, Priority.CRITICAL, Status.ASSIGNED, "TECH-02", false, now.minusHours(2), "");
    }

    private static void add(TicketManager m, int n, String req, String dept, String contact, String title, String desc,
                            Category c, Priority p, Status s, String tech, boolean onSite, LocalDateTime created,
                            String notes) throws ValidationException {
        LocalDateTime resolved = (s == Status.RESOLVED || s == Status.CLOSED) ? created.plusHours(3) : null;
        m.importTicket(new Ticket(String.format("TKT-%04d", n), req, dept, contact, title, desc, c, p, s, tech,
                onSite, created, created.plusHours(1), resolved, notes.isEmpty() ? "" : "[" + created.plusHours(1).toString().substring(0, 16).replace('T', ' ') + "] " + notes));
    }
}
