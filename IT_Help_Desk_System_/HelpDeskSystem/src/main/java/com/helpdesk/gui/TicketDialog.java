package com.helpdesk.gui;

import com.helpdesk.model.Ticket;
import javax.swing.*;
import java.awt.*;

public class TicketDialog extends JDialog {
    private final JTextField requester = new JTextField(22);
    private final JTextArea issue = new JTextArea(4, 22);
    private final JComboBox<String> category = new JComboBox<>(new String[]{"Hardware", "Software", "Network", "Account Access", "Other"});
    private final JComboBox<String> priority = new JComboBox<>(new String[]{"Low", "Medium", "High", "Critical"});
    private final JTextField technician = new JTextField(22);
    private final JComboBox<String> status = new JComboBox<>(new String[]{"Open", "Pending", "Assigned", "In Progress", "Resolved"});
    private final JTextArea notes = new JTextArea(3, 22);
    private Ticket result;
    private final Ticket original;

    public TicketDialog(Frame owner, Ticket ticket) {
        super(owner, ticket == null ? "Create Support Ticket" : "Update Support Ticket", true);
        original = ticket;
        issue.setLineWrap(true); issue.setWrapStyleWord(true); notes.setLineWrap(true); notes.setWrapStyleWord(true);
        JPanel fields = new JPanel(new GridBagLayout()); fields.setBorder(BorderFactory.createEmptyBorder(14, 16, 8, 16));
        GridBagConstraints g = new GridBagConstraints(); g.insets = new Insets(5, 5, 5, 5); g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        addField(fields, g, 0, "Requester name", requester);
        addField(fields, g, 1, "Issue description", new JScrollPane(issue));
        addField(fields, g, 2, "Issue category", category);
        addField(fields, g, 3, "Priority", priority);
        addField(fields, g, 4, "Assigned technician", technician);
        addField(fields, g, 5, "Ticket status", status);
        addField(fields, g, 6, "Resolution notes", new JScrollPane(notes));
        if (ticket != null) {
            requester.setText(ticket.getRequesterName()); issue.setText(ticket.getIssueDescription()); category.setSelectedItem(ticket.getCategory());
            priority.setSelectedItem(ticket.getPriority()); technician.setText(ticket.getTechnician()); status.setSelectedItem(ticket.getStatus()); notes.setText(ticket.getResolutionNotes());
        }
        JButton save = new JButton("Save Ticket"); JButton cancel = new JButton("Cancel");
        save.addActionListener(e -> save()); cancel.addActionListener(e -> dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT)); buttons.add(cancel); buttons.add(save);
        setLayout(new BorderLayout()); add(fields, BorderLayout.CENTER); add(buttons, BorderLayout.SOUTH);
        pack(); setResizable(false); setLocationRelativeTo(owner);
    }

    private void addField(JPanel panel, GridBagConstraints g, int row, String label, Component component) {
        g.gridx = 0; g.gridy = row; g.weightx = 0; panel.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1; panel.add(component, g);
    }

    private void save() {
        String name = requester.getText().trim(), description = issue.getText().trim();
        if (name.isEmpty() || description.isEmpty()) { JOptionPane.showMessageDialog(this, "Requester name and issue description are required.", "Missing information", JOptionPane.WARNING_MESSAGE); return; }
        String selectedStatus = (String) status.getSelectedItem(); String resolution = notes.getText().trim();
        if ("Resolved".equals(selectedStatus) && resolution.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter resolution notes before marking a ticket as Resolved.", "Missing resolution notes", JOptionPane.WARNING_MESSAGE); return; }
        result = new Ticket(original == null ? 0 : original.getTicketId(), name, description,
                (String) category.getSelectedItem(), (String) priority.getSelectedItem(), technician.getText().trim(), selectedStatus, resolution,
                original == null ? null : original.getCreatedAt());
        dispose();
    }
    public Ticket getTicket() { return result; }
}
