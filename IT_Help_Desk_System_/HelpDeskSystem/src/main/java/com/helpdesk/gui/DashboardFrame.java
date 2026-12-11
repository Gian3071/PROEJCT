package com.helpdesk.gui;

import com.helpdesk.dao.TicketDAO;
import com.helpdesk.model.Ticket;
import com.helpdesk.service.TicketService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

public class DashboardFrame extends JFrame {
    private final TicketService service = new TicketService(new TicketDAO());
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Requester", "Issue", "Category", "Priority", "Technician", "Status", "Created"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField search = new JTextField(20);
    private final JComboBox<String> filter = new JComboBox<>(new String[]{"All", "Open", "Pending", "Assigned", "In Progress", "Resolved"});
    private final JLabel totalLabel = new JLabel("Total: 0");
    private final JLabel openLabel = new JLabel("Open: 0");
    private final JLabel pendingLabel = new JLabel("Pending: 0");
    private final JLabel resolvedLabel = new JLabel("Resolved: 0");

    public DashboardFrame() {
        super("IT Help Desk | Support Ticket Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); setMinimumSize(new Dimension(1050, 650)); setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(245, 247, 251));
        JPanel root = new JPanel(new BorderLayout(12, 12)); root.setBorder(new EmptyBorder(18, 20, 18, 20)); root.setOpaque(false);
        root.add(header(), BorderLayout.NORTH); root.add(center(), BorderLayout.CENTER); root.add(footer(), BorderLayout.SOUTH);
        setContentPane(root); refresh();
    }

    private JPanel header() {
        JPanel panel = new JPanel(new BorderLayout()); panel.setOpaque(false);
        JPanel title = new JPanel(new GridLayout(2, 1)); title.setOpaque(false);
        JLabel h = new JLabel("IT Help Desk"); h.setFont(new Font("SansSerif", Font.BOLD, 27)); h.setForeground(new Color(26, 43, 71));
        JLabel sub = new JLabel("Support Ticket Management System"); sub.setForeground(new Color(100, 113, 132));
        title.add(h); title.add(sub); panel.add(title, BorderLayout.WEST);
        JButton add = new JButton("+ New Ticket"); stylePrimary(add); add.addActionListener(e -> addTicket()); panel.add(add, BorderLayout.EAST);
        return panel;
    }

    private JPanel center() {
        JPanel panel = new JPanel(new BorderLayout(10, 12)); panel.setOpaque(false);
        JPanel stats = new JPanel(new GridLayout(1, 4, 10, 0)); stats.setOpaque(false);
        stats.add(statCard(totalLabel, "TOTAL TICKETS")); stats.add(statCard(openLabel, "OPEN")); stats.add(statCard(pendingLabel, "PENDING")); stats.add(statCard(resolvedLabel, "RESOLVED"));
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4)); tools.setOpaque(false);
        tools.add(new JLabel("Search:")); tools.add(search); tools.add(new JLabel("Status:")); tools.add(filter);
        JButton find = new JButton("Apply"); find.addActionListener(e -> refresh()); tools.add(find);
        JButton clear = new JButton("Clear"); clear.addActionListener(e -> { search.setText(""); filter.setSelectedItem("All"); refresh(); }); tools.add(clear);
        JPanel top = new JPanel(new BorderLayout(0, 8)); top.setOpaque(false); top.add(stats, BorderLayout.NORTH); top.add(tools, BorderLayout.SOUTH);
        panel.add(top, BorderLayout.NORTH);
        table.setRowHeight(27); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false); table.setFillsViewportHeight(true);
        JScrollPane scroll = new JScrollPane(table); scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 226, 235)));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel statCard(JLabel value, String caption) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 3)); card.setBackground(Color.WHITE); card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(225, 230, 238)), new EmptyBorder(10, 14, 10, 14)));
        value.setFont(new Font("SansSerif", Font.BOLD, 22)); value.setForeground(new Color(32, 64, 105));
        JLabel label = new JLabel(caption); label.setFont(new Font("SansSerif", Font.BOLD, 10)); label.setForeground(new Color(110, 122, 140));
        card.add(value); card.add(label); return card;
    }

    private JPanel footer() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0)); panel.setOpaque(false);
        JButton edit = new JButton("Edit / Update"); JButton delete = new JButton("Delete"); JButton report = new JButton("View Reports"); JButton refreshButton = new JButton("Refresh");
        edit.addActionListener(e -> editTicket()); delete.addActionListener(e -> deleteTicket()); report.addActionListener(e -> showReport()); refreshButton.addActionListener(e -> refresh());
        panel.add(edit); panel.add(delete); panel.add(report); panel.add(refreshButton); return panel;
    }

    private void stylePrimary(JButton button) { button.setBackground(new Color(35, 91, 155)); button.setForeground(Color.WHITE); button.setFocusPainted(false); button.setBorder(new EmptyBorder(10, 16, 10, 16)); }

    private void addTicket() {
        TicketDialog dialog = new TicketDialog(this, null); dialog.setVisible(true);
        if (dialog.getTicket() != null) runAction(() -> service.addTicket(dialog.getTicket()), "Ticket created successfully.");
    }
    private void editTicket() {
        Ticket selected = selectedTicket(); if (selected == null) return;
        TicketDialog dialog = new TicketDialog(this, selected); dialog.setVisible(true);
        if (dialog.getTicket() != null) runAction(() -> service.updateTicket(dialog.getTicket()), "Ticket updated successfully.");
    }
    private void deleteTicket() {
        Ticket selected = selectedTicket(); if (selected == null) return;
        int answer = JOptionPane.showConfirmDialog(this, "Delete ticket #" + selected.getTicketId() + "?", "Confirm deletion", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) runAction(() -> service.deleteTicket(selected.getTicketId()), "Ticket deleted successfully.");
    }
    private Ticket selectedTicket() {
        int viewRow = table.getSelectedRow(); if (viewRow < 0) { JOptionPane.showMessageDialog(this, "Please select a ticket first.", "No ticket selected", JOptionPane.WARNING_MESSAGE); return null; }
        int row = table.convertRowIndexToModel(viewRow); int id = (int) model.getValueAt(row, 0);
        try { List<Ticket> found = service.getTickets(String.valueOf(id), "All"); for (Ticket t : found) if (t.getTicketId() == id) return t; }
        catch (SQLException e) { showError(e); }
        return null;
    }
    private void refresh() {
        try {
            model.setRowCount(0); List<Ticket> tickets = service.getTickets(search.getText(), (String) filter.getSelectedItem());
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm");
            for (Ticket t : tickets) model.addRow(new Object[]{t.getTicketId(), t.getRequesterName(), t.getIssueDescription(), t.getCategory(), t.getPriority(), t.getTechnician(), t.getStatus(), t.getCreatedAt() == null ? "" : format.format(t.getCreatedAt())});
            totalLabel.setText("" + service.count("All")); openLabel.setText("" + service.count("Open")); pendingLabel.setText("" + service.count("Pending")); resolvedLabel.setText("" + service.count("Resolved"));
        } catch (SQLException e) { showError(e); }
    }
    private void showReport() {
        try {
            String message = "HELP DESK TICKET SUMMARY\n\nTotal tickets: " + service.count("All") + "\nOpen tickets: " + service.count("Open") + "\nPending tickets: " + service.count("Pending") + "\nResolved tickets: " + service.count("Resolved") + "\nAssigned tickets: " + service.count("Assigned") + "\nIn Progress: " + service.count("In Progress");
            JOptionPane.showMessageDialog(this, message, "Ticket Reports", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException e) { showError(e); }
    }
    private void runAction(SqlAction action, String success) {
        try { action.run(); refresh(); JOptionPane.showMessageDialog(this, success, "Success", JOptionPane.INFORMATION_MESSAGE); }
        catch (Exception e) { JOptionPane.showMessageDialog(this, e.getMessage(), "Unable to complete action", JOptionPane.ERROR_MESSAGE); }
    }
    private void showError(Exception e) { JOptionPane.showMessageDialog(this, e.getMessage(), "Database error", JOptionPane.ERROR_MESSAGE); }
    @FunctionalInterface private interface SqlAction { void run() throws Exception; }
}
