package helpdesk.ui;

import helpdesk.model.*;
import helpdesk.service.TicketManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Home screen: live counts, navigation buttons and the most urgent active tickets. */
public class DashboardPanel extends JPanel {
    private final TicketManager mgr;
    private final JLabel[] counts = new JLabel[5];
    private final JLabel lblHello = new JLabel(" "), lblSummary = new JLabel(" ");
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
        lblHello.setFont(lblHello.getFont().deriveFont(Font.BOLD, 24f));
        lblSummary.setFont(lblSummary.getFont().deriveFont(Font.PLAIN, 14f));
        JPanel hello = new JPanel(new GridLayout(2, 1, 0, 2));
        hello.setOpaque(false);
        hello.add(lblHello);
        hello.add(lblSummary);
        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(hello, BorderLayout.NORTH);
        top.add(cards, BorderLayout.CENTER);
        center.add(top, BorderLayout.NORTH);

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

        JTable urgent = Ui.table(urgentModel, "Nothing urgent right now. Enjoy the quiet!");
        urgent.getColumnModel().getColumn(2).setCellRenderer(new PillRenderer());
        urgent.getColumnModel().getColumn(3).setCellRenderer(new PillRenderer());
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Most urgent active tickets"));
        tablePanel.add(new JScrollPane(urgent), BorderLayout.CENTER);
        mid.add(tablePanel, BorderLayout.CENTER);
        JLabel tip = new JLabel("Tip: open Manage Tickets, click a ticket, then use the Workflow box to assign it or move it forward.");
        tip.setFont(tip.getFont().deriveFont(Font.ITALIC, 12f));
        mid.add(tip, BorderLayout.SOUTH);
        center.add(mid, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private void updateGreeting() {
        int hour = LocalTime.now().getHour();
        String part = hour < 12 ? "Good morning" : hour < 18 ? "Good afternoon" : "Good evening";
        int waiting = mgr.countStatus(Status.OPEN);
        int overdue = mgr.countOverdue();
        int active = waiting + mgr.countStatus(Status.ASSIGNED) + mgr.countStatus(Status.IN_PROGRESS) + mgr.countStatus(Status.PENDING);
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d"));
        String summary;
        if (active == 0) {
            summary = "All caught up - there are no active tickets right now. Nice work!";
        } else {
            summary = active + (active == 1 ? " active ticket" : " active tickets");
            if (waiting > 0) summary += ", " + waiting + " still waiting for a technician";
            summary += overdue > 0 ? ", and " + overdue + " past the target time. Let's tackle the urgent ones first."
                                   : ". Nothing is overdue - great job keeping up!";
        }
        lblHello.setText(part + "! It's " + today + ".");
        lblSummary.setText(summary);
    }

    public void refresh() {
        updateGreeting();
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