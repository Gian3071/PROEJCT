package helpdesk.ui;

import helpdesk.model.*;
import helpdesk.service.TicketManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Home screen: live counts, navigation buttons and the most urgent active tickets. */
public class DashboardPanel extends JPanel {
    private final TicketManager mgr;
    private final JLabel[] counts = new JLabel[5];
    private final DefaultTableModel urgentModel = Ui.readOnlyModel("Ticket", "Title", "Priority", "Status", "Technician");

    public DashboardPanel(TicketManager mgr, MainFrame frame) {
        this.mgr = mgr;
        setLayout(new BorderLayout());
        setBackground(Ui.BG);
        add(Ui.headerBar("IT Help Desk and Support Ticket Management System", null), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel cards = new JPanel(new GridLayout(1, 5, 10, 0));
        cards.setOpaque(false);
        String[] names = {"Open", "In Progress", "Pending", "Resolved", "Overdue"};
        Color[] colors = {Ui.ACCENT, Ui.PRIMARY, new Color(0xB9770E), Ui.SUCCESS, Ui.DANGER};
        for (int i = 0; i < 5; i++) {
            JPanel card = new RoundedPanel(new BorderLayout(), colors[i]);
            card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
            counts[i] = new JLabel("0", SwingConstants.CENTER);
            counts[i].setForeground(Color.WHITE);
            counts[i].setFont(counts[i].getFont().deriveFont(Font.BOLD, 34f));
            JLabel nm = new JLabel(names[i], SwingConstants.CENTER);
            nm.setForeground(Color.WHITE);
            card.add(counts[i], BorderLayout.CENTER);
            card.add(nm, BorderLayout.SOUTH);
            cards.add(card);
        }
        center.add(cards, BorderLayout.NORTH);

        JPanel nav = new JPanel(new GridLayout(1, 3, 10, 0));
        nav.setOpaque(false);
        JButton b1 = Ui.button("Manage Tickets", Ui.PRIMARY);
        JButton b2 = Ui.button("Manage Technicians", Ui.PRIMARY);
        JButton b3 = Ui.button("Reports", Ui.PRIMARY);
        for (JButton b : new JButton[]{b1, b2, b3}) {
            b.setFont(b.getFont().deriveFont(Font.BOLD, 15f));
            b.setPreferredSize(new Dimension(100, 48));
            nav.add(b);
        }
        b1.addActionListener(e -> frame.show(MainFrame.TICKETS));
        b2.addActionListener(e -> frame.show(MainFrame.TECHS));
        b3.addActionListener(e -> frame.show(MainFrame.REPORTS));
        JPanel mid = new JPanel(new BorderLayout(0, 10));
        mid.setOpaque(false);
        mid.add(nav, BorderLayout.NORTH);

        JTable urgent = Ui.table(urgentModel);
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Most urgent active tickets"));
        tablePanel.add(new JScrollPane(urgent), BorderLayout.CENTER);
        mid.add(tablePanel, BorderLayout.CENTER);
        center.add(mid, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    public void refresh() {
        counts[0].setText(String.valueOf(mgr.countStatus(Status.OPEN) + mgr.countStatus(Status.ASSIGNED)));
        counts[1].setText(String.valueOf(mgr.countStatus(Status.IN_PROGRESS)));
        counts[2].setText(String.valueOf(mgr.countStatus(Status.PENDING)));
        counts[3].setText(String.valueOf(mgr.countStatus(Status.RESOLVED) + mgr.countStatus(Status.CLOSED)));
        counts[4].setText(String.valueOf(mgr.countOverdue()));
        urgentModel.setRowCount(0);
        List<Ticket> active = mgr.ticketsWithStatus(Status.OPEN, Status.ASSIGNED, Status.IN_PROGRESS, Status.PENDING);
        for (int i = 0; i < Math.min(6, active.size()); i++) {
            Ticket t = active.get(i);
            urgentModel.addRow(new Object[]{t.getId(), t.getTitle(), t.getPriority(), t.getStatus(), mgr.technicianName(t.getTechnicianId())});
        }
    }
}
