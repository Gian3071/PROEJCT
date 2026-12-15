package helpdesk.ui;

import helpdesk.service.ReportGenerator;
import helpdesk.service.TicketManager;
import helpdesk.service.ValidationException;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import javax.swing.*;

/** Generates and exports the summary reports. */
public class ReportPanel extends JPanel {
    private static final String[] TYPES = {"Ticket summary (all statuses)", "Open tickets", "Pending tickets",
            "Resolved tickets", "Overdue tickets", "Technician workload"};
    private final ReportGenerator gen;
    private final JComboBox<String> cboType = new JComboBox<>(TYPES);
    private final JTextField txtFrom = new HintField("yyyy-MM-dd", 9), txtTo = new HintField("yyyy-MM-dd", 9);
    private final JTextArea output = new JTextArea();

    public ReportPanel(TicketManager mgr, MainFrame frame) {
        this.gen = new ReportGenerator(mgr);
        setLayout(new BorderLayout());
        add(Ui.headerBar("Reports", () -> frame.show(MainFrame.DASH)), BorderLayout.NORTH);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.add(new JLabel("Report:"));
        top.add(cboType);
        top.add(new JLabel("From (yyyy-MM-dd):"));
        top.add(txtFrom);
        top.add(new JLabel("To:"));
        top.add(txtTo);
        JButton gb = Ui.button("Generate", Ui.SUCCESS), eb = Ui.button("Export to .txt", Ui.ACCENT);
        top.add(gb);
        top.add(eb);
        JLabel note = new JLabel("(date range applies to the summary report)");
        top.add(note);

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        output.setText("Choose a report and press Generate.");
        JPanel body = new JPanel(new BorderLayout());
        body.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        body.add(top, BorderLayout.NORTH);
        body.add(new JScrollPane(output), BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        gb.addActionListener(e -> Ui.guard(this, this::generate));
        eb.addActionListener(e -> Ui.guard(this, this::export));
    }

    private void generate() throws ValidationException {
        LocalDate from = Ui.parseDate(txtFrom.getText(), "'From' date");
        LocalDate to = Ui.parseDate(txtTo.getText(), "'To' date");
        if (from != null && to != null && from.isAfter(to))
            throw new ValidationException("'From' date cannot be later than 'To' date.");
        switch (cboType.getSelectedIndex()) {
            case 0 -> output.setText(gen.fullSummary(from, to));
            case 1 -> output.setText(gen.openTickets());
            case 2 -> output.setText(gen.pendingTickets());
            case 3 -> output.setText(gen.resolvedTickets());
            case 4 -> output.setText(gen.overdueTickets());
            default -> output.setText(gen.workloadReport());
        }
        output.setCaretPosition(0);
    }

    private void export() throws ValidationException {
        if (output.getText().startsWith("Choose a report")) throw new ValidationException("Generate a report first.");
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("helpdesk-report.txt"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try (FileWriter w = new FileWriter(fc.getSelectedFile())) {
            w.write(output.getText());
            Ui.success(this, "Report saved to " + fc.getSelectedFile().getName());
        } catch (IOException ex) {
            throw new ValidationException("Could not save the file: " + ex.getMessage());
        }
    }
}
