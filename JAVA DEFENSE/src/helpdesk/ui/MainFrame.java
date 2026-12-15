package helpdesk.ui;

import helpdesk.data.SampleData;
import helpdesk.service.TicketManager;
import java.awt.*;
import javax.swing.*;

/** Main window: a menu bar plus CardLayout screens (Dashboard, Tickets, Technicians, Reports). */
public final class MainFrame extends JFrame {
    public static final String DASH = "dash", TICKETS = "tickets", TECHS = "techs", REPORTS = "reports";

    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final DashboardPanel dashboard;
    private final TicketPanel tickets;
    private final TechnicianPanel techs;
    private final ReportPanel reports;
    private final TicketManager mgr;

    public MainFrame(TicketManager mgr, String storageNote) {
        super("IT Help Desk - Support Ticket Management System");
        this.mgr = mgr;
        dashboard = new DashboardPanel(mgr, this);
        tickets = new TicketPanel(mgr, this);
        techs = new TechnicianPanel(mgr, this);
        reports = new ReportPanel(mgr, this);
        root.add(dashboard, DASH);
        root.add(tickets, TICKETS);
        root.add(techs, TECHS);
        root.add(reports, REPORTS);
        add(root, BorderLayout.CENTER);

        JLabel status = new JLabel("  " + storageNote);
        status.setBorder(BorderFactory.createEmptyBorder(3, 4, 3, 4));
        add(status, BorderLayout.SOUTH);
        setJMenuBar(buildMenu());

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1250, 800);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);
        show(DASH);
        SwingUtilities.invokeLater(() -> {
            Theme.applyTo(this);
            Ui.success(this, "Welcome back! Your help desk is ready.");
        });
    }

    private JMenuBar buildMenu() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        JMenuItem sample = new JMenuItem("Load sample data");
        sample.addActionListener(e -> Ui.guard(this, () -> {
            SampleData.load(mgr);
            show(DASH);
            Ui.success(this, "Sample data loaded (existing records were kept).");
        }));
        JMenuItem exit = new JMenuItem("Exit");
        exit.addActionListener(e -> System.exit(0));
        file.add(sample);
        file.addSeparator();
        file.add(exit);
        JMenu help = new JMenu("Help");
        JMenuItem about = new JMenuItem("Workflow guide");
        about.addActionListener(e -> Ui.info(this, "How tickets move along",
                """
                Ticket workflow:
                Open -> Assigned -> In Progress -> Pending <-> In Progress -> Resolved -> Closed
                Resolved tickets can be reopened (In Progress). Open/Assigned tickets can be cancelled.
                
                Target times: Critical 4h, High 8h, Medium 24h, Low 72h.
                A technician can hold at most """ + TicketManager.MAX_ACTIVE_PER_TECH + " active tickets."));
        help.add(about);
        bar.add(file);
        bar.add(help);
        return bar;
    }

    public void show(String name) {
        dashboard.refresh();
        tickets.refresh();
        techs.refresh();
        cards.show(root, name);
    }
}
