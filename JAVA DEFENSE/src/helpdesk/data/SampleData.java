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
            {"TECH-01", "Mario Santos", "NETWORK"}, {"TECH-02", "Lea Fernandez", "SOFTWARE"},
            {"TECH-03", "Ramon Dela Cruz", "HARDWARE"}, {"TECH-04", "Ana Villanueva", "ACCOUNT_ACCESS"},
            {"TECH-05", "Jun Bautista", "PRINTER"}};
        for (String[] t : techs) {
            boolean exists = m.findTechnician(t[0]) != null;
            if (!exists) m.addTechnician(t[0], t[1], Category.valueOf(t[2]), true);
        }
        LocalDateTime now = LocalDateTime.now();
        add(m, 1, "Maria Lopez", "Registrar", "mlopez@school.edu", "Wi-Fi keeps disconnecting", "Wi-Fi drops every few minutes in the registrar office.", Category.NETWORK, Priority.HIGH, Status.IN_PROGRESS, "TECH-01", false, now.minusHours(10), "Checked access point, replacing cable.");
        add(m, 2, "Pedro Reyes", "Accounting", "09171234567", "Cannot open payroll software", "Payroll app shows error 0x80004005 on launch.", Category.SOFTWARE, Priority.CRITICAL, Status.ASSIGNED, "TECH-02", false, now.minusHours(2), "");
        add(m, 3, "Carla Ramos", "Library", "cramos@school.edu", "Printer shows paper jam", "Library printer says paper jam but tray is empty.", Category.PRINTER, Priority.LOW, Status.OPEN, null, true, now.minusHours(5), "");
        add(m, 4, "Dennis Uy", "HR", "duy@school.edu", "Forgot email password", "Locked out of the mailbox after three tries.", Category.ACCOUNT_ACCESS, Priority.MEDIUM, Status.RESOLVED, "TECH-04", false, now.minusDays(2), "Password reset and verified login.");
        add(m, 5, "Grace Tan", "CCS Faculty", "gtan@school.edu", "Projector has no display", "Lab 2 projector shows no signal from the HDMI port.", Category.HARDWARE, Priority.HIGH, Status.PENDING, "TECH-03", true, now.minusDays(1), "Waiting for replacement HDMI cable from supplier.");
        add(m, 6, "Ivan Cruz", "Guidance", "09189876543", "Computer is very slow", "Desktop takes 10 minutes to boot.", Category.HARDWARE, Priority.MEDIUM, Status.CLOSED, "TECH-03", false, now.minusDays(4), "Replaced hard drive with SSD; user confirmed.");
        add(m, 7, "Helen Go", "Cashier", "hgo@school.edu", "Need Office installed", "New cashier PC has no office suite installed.", Category.SOFTWARE, Priority.LOW, Status.OPEN, null, false, now.minusHours(30), "");
        add(m, 8, "Paolo Diaz", "Clinic", "pdiaz@school.edu", "Email not sending attachments", "Emails with attachments stay in the outbox.", Category.EMAIL, Priority.MEDIUM, Status.CANCELLED, null, false, now.minusDays(3), "Cancelled: user found the file was over the size limit.");
    }

    private static void add(TicketManager m, int n, String req, String dept, String contact, String title, String desc,
                            Category c, Priority p, Status s, String tech, boolean onSite, LocalDateTime created,
                            String notes) throws ValidationException {
        LocalDateTime resolved = (s == Status.RESOLVED || s == Status.CLOSED) ? created.plusHours(3) : null;
        m.importTicket(new Ticket(String.format("TKT-%04d", n), req, dept, contact, title, desc, c, p, s, tech,
                onSite, created, created.plusHours(1), resolved, notes.isEmpty() ? "" : "[" + created.plusHours(1).toString().substring(0, 16).replace('T', ' ') + "] " + notes));
    }
}
