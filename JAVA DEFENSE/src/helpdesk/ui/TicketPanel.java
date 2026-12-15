package helpdesk.ui;

import helpdesk.model.*;
import helpdesk.service.TicketManager;
import helpdesk.service.ValidationException;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Create, search, edit, assign, move through the workflow, cancel and delete tickets. */
public class TicketPanel extends JPanel {
    private static final String ALL = "All";
    private static final String NONE = "-- Unassigned --";

    private final TicketManager mgr;

    // form
    private final JTextField txtId = new JTextField("(auto)"), txtRequester = new HintField("e.g. Mar Itez"),
            txtContact = new HintField("09XXXXXXXXX, gmail or .edu.ph email"),
            txtTitle = new HintField("A short summary of the problem");
    private final JTextArea txtDesc = Ui.area(2), txtNotes = Ui.area(2);
    private final JComboBox<String> cboDept = new JComboBox<>(Departments.comboItems());
    private final JComboBox<Category> cboCategory = new JComboBox<>(Category.values());
    private final JComboBox<Priority> cboPriority = new JComboBox<>(Priority.values());
    private final JCheckBox chkOnSite = new JCheckBox("Needs on-site visit");
    private final JComboBox<Object> cboTech = new JComboBox<>();
    private final JComboBox<Status> cboNext = new JComboBox<>();
    private final JLabel lblInfo = new JLabel(" ");

    // filters
    private final JTextField txtSearch = new HintField("ID, title, name...", 12),
            txtFrom = new HintField("yyyy-MM-dd", 8), txtTo = new HintField("yyyy-MM-dd", 8);
    private final JComboBox<Object> fStatus = new JComboBox<>(), fPriority = new JComboBox<>(), fCategory = new JComboBox<>();
    private final JCheckBox chkOverdue = new JCheckBox("Overdue only");

    private final DefaultTableModel model = Ui.readOnlyModel("Ticket", "Title", "Requester", "Category", "Priority",
            "Status", "Technician", "Reported", "Due");
    private final JTable table = Ui.table(model, "No tickets match your search. Try clearing the filters, or add a new ticket.");
    private final StatusStepper stepper = new StatusStepper();
    private List<Ticket> shown = new ArrayList<>();
    private Ticket selected;

    public TicketPanel(TicketManager mgr, MainFrame frame) {
        this.mgr = mgr;
        setLayout(new BorderLayout());
        add(Ui.headerBar("Tickets", () -> frame.show(MainFrame.DASH)), BorderLayout.NORTH);
        txtId.setEditable(false);
        fillFilterCombos();
        cboDept.setPrototypeDisplayValue("CCS - College of Computer Studies");

        JScrollPane formScroll = new JScrollPane(buildForm());
        formScroll.setPreferredSize(new Dimension(450, 100));
        formScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel right = new JPanel(new BorderLayout(0, 4));
        right.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 8));
        right.add(buildFilters(), BorderLayout.NORTH);
        table.setDefaultRenderer(Object.class, new RowRenderer());
        int[] widths = {85, 200, 105, 95, 80, 105, 115, 125, 125};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.getColumnModel().getColumn(4).setCellRenderer(new PillRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new PillRenderer());
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) loadSelected(); });
        right.add(new JScrollPane(table), BorderLayout.CENTER);
        formScroll.setMinimumSize(new Dimension(320, 100));
        right.setMinimumSize(new Dimension(400, 100));
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, formScroll, right);
        split.setDividerLocation(450);
        split.setDividerSize(8);
        split.setContinuousLayout(true);
        split.setBorder(BorderFactory.createEmptyBorder());
        add(split, BorderLayout.CENTER);
    }

    // ---------------------------------------------------------------- layout
    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Ticket details"));
        int r = 0;
        Ui.addRow(form, r++, "Ticket ID", txtId);
        Ui.addRow(form, r++, "Requester *", txtRequester);
        Ui.addRow(form, r++, "Department *", cboDept);
        Ui.addRow(form, r++, "Contact *", txtContact);
        Ui.addRow(form, r++, "Issue title *", txtTitle);
        Ui.addRow(form, r++, "Description *", new JScrollPane(txtDesc));
        Ui.addRow(form, r++, "Category", cboCategory);
        Ui.addRow(form, r++, "Priority", cboPriority);
        Ui.addRow(form, r++, "", chkOnSite);

        JButton add = Ui.button("Add Ticket", Ui.SUCCESS), upd = Ui.button("Update", Ui.ACCENT);
        JButton del = Ui.button("Delete", Ui.DANGER), clr = Ui.button("New / Clear", Ui.NEUTRAL);
        JPanel b1 = new JPanel(new GridLayout(1, 4, 5, 0));
        b1.add(add); b1.add(upd); b1.add(del); b1.add(clr);
        addWide(form, r++, b1);

        JPanel wf = new JPanel(new GridBagLayout());
        wf.setBorder(BorderFactory.createTitledBorder("Workflow"));
        int w = 0;
        addWide(wf, w++, stepper);
        Ui.addRow(wf, w++, "Technician", cboTech);
        JButton assign = Ui.button("Assign Technician", Ui.PRIMARY);
        addWide(wf, w++, assign);
        Ui.addRow(wf, w++, "Next status", cboNext);
        Ui.addRow(wf, w++, "Notes", new JScrollPane(txtNotes));
        JButton apply = Ui.button("Apply Status Change", Ui.PRIMARY), cancel = Ui.button("Cancel Ticket", Ui.DANGER);
        JPanel b2 = new JPanel(new GridLayout(1, 2, 5, 0));
        b2.add(apply); b2.add(cancel);
        addWide(wf, w++, b2);
        addWide(wf, w++, new JLabel("<html><i>Notes are required for Pending, Resolved, Reopen and Cancel.</i></html>"));
        addWide(form, r++, wf);
        addWide(form, r++, lblInfo);

        add.addActionListener(e -> Ui.guard(this, this::onAdd));
        upd.addActionListener(e -> Ui.guard(this, this::onUpdate));
        del.addActionListener(e -> Ui.guard(this, this::onDelete));
        clr.addActionListener(e -> clearForm());
        assign.addActionListener(e -> Ui.guard(this, this::onAssign));
        apply.addActionListener(e -> Ui.guard(this, this::onStatus));
        cancel.addActionListener(e -> Ui.guard(this, this::onCancel));

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 4));
        wrap.add(form, BorderLayout.NORTH);
        return wrap;
    }

    private void addWide(JPanel p, int row, JComponent c) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = row; g.gridwidth = 2; g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(4, 4, 4, 4);
        p.add(c, g);
    }

    private JPanel buildFilters() {
        JPanel f = new JPanel(new GridLayout(2, 1));
        f.setBorder(BorderFactory.createTitledBorder("Search and filter"));
        JPanel a = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        a.add(new JLabel("Search:")); a.add(txtSearch);
        a.add(new JLabel("Status:")); a.add(fStatus);
        a.add(new JLabel("Priority:")); a.add(fPriority);
        a.add(new JLabel("Category:")); a.add(fCategory);
        JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        b.add(new JLabel("Reported from (yyyy-MM-dd):")); b.add(txtFrom);
        b.add(new JLabel("to:")); b.add(txtTo);
        b.add(chkOverdue);
        JButton go = Ui.button("Apply", Ui.ACCENT), clear = Ui.button("Reset", Ui.NEUTRAL);
        b.add(go); b.add(clear);
        f.add(a); f.add(b);
        go.addActionListener(e -> Ui.guard(this, this::refresh));
        txtSearch.addActionListener(e -> Ui.guard(this, this::refresh));
        clear.addActionListener(e -> {
            txtSearch.setText(""); txtFrom.setText(""); txtTo.setText(""); chkOverdue.setSelected(false);
            fStatus.setSelectedIndex(0); fPriority.setSelectedIndex(0); fCategory.setSelectedIndex(0);
            Ui.guard(this, this::refresh);
        });
        return f;
    }

    private void fillFilterCombos() {
        fStatus.addItem(ALL); for (Status s : Status.values()) fStatus.addItem(s);
        fPriority.addItem(ALL); for (Priority p : Priority.values()) fPriority.addItem(p);
        fCategory.addItem(ALL); for (Category c : Category.values()) fCategory.addItem(c);
    }

    // ---------------------------------------------------------------- actions
    private void onAdd() throws ValidationException {
        Ticket t = mgr.createTicket(txtRequester.getText(), cboDept.getSelectedItem().toString(), txtContact.getText(), txtTitle.getText(),
                txtDesc.getText(), (Category) cboCategory.getSelectedItem(), (Priority) cboPriority.getSelectedItem(),
                chkOnSite.isSelected());
        clearForm();
        refresh();
        Ui.success(this, "Ticket " + t.getId() + " created. Target resolution: " + t.getDueAt().format(Ui.DT) + ".");
    }

    private void onUpdate() throws ValidationException {
        Ticket t = requireSelected();
        mgr.updateTicket(t.getId(), txtRequester.getText(), cboDept.getSelectedItem().toString(), txtContact.getText(), txtTitle.getText(),
                txtDesc.getText(), (Category) cboCategory.getSelectedItem(), (Priority) cboPriority.getSelectedItem(),
                chkOnSite.isSelected());
        refresh();
        Ui.success(this, "Ticket " + t.getId() + " updated.");
    }

    private void onDelete() throws ValidationException {
        Ticket t = requireSelected();
        if (!Ui.confirm(this, "Delete ticket " + t.getId() + "? This cannot be undone.")) return;
        mgr.deleteTicket(t.getId());
        clearForm();
        refresh();
        Ui.success(this, "Ticket " + t.getId() + " deleted.");
    }

    private void onAssign() throws ValidationException {
        Ticket t = requireSelected();
        Object o = cboTech.getSelectedItem();
        if (!(o instanceof Technician)) throw new ValidationException("Please choose a technician to assign.");
        mgr.assignTechnician(t.getId(), ((Technician) o).getId());
        refresh();
        Ui.success(this, "Ticket " + t.getId() + " assigned to " + ((Technician) o).getName() + ".");
        reselect(t.getId());
    }

    private void onStatus() throws ValidationException {
        Ticket t = requireSelected();
        Status next = (Status) cboNext.getSelectedItem();
        // ask before closing, because Closed is final
        if (next == Status.CLOSED && !Ui.confirm(this,
            "Close ticket " + t.getId() + "?\n\nOnce a ticket is closed, it cannot be reopened. Are you sure?")) {
        return;
        }   
        mgr.changeStatus(t.getId(), next, txtNotes.getText());
        refresh();
        Ui.success(this, "Ticket " + t.getId() + " is now " + next + ".");
        reselect(t.getId());
    }

    private void onCancel() throws ValidationException {
        Ticket t = requireSelected();
        if (!Ui.confirm(this, "Cancel ticket " + t.getId() + "?")) return;
        mgr.cancelTicket(t.getId(), txtNotes.getText());
        refresh();
        Ui.success(this, "Ticket " + t.getId() + " cancelled.");
        reselect(t.getId());
    }

    private Ticket requireSelected() throws ValidationException {
        if (selected == null) throw new ValidationException("Select a ticket from the table first.");
        return mgr.findTicket(selected.getId());
    }

    // ---------------------------------------------------------------- display
    private void loadSelected() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= shown.size()) return;
        selected = shown.get(r);
        Ticket t = selected;
        txtId.setText(t.getId());
        txtRequester.setText(t.getRequesterName());
        cboDept.setSelectedItem(t.getDepartment());
        txtContact.setText(t.getContact());
        txtTitle.setText(t.getTitle());
        txtDesc.setText(t.getDescription());
        cboCategory.setSelectedItem(t.getCategory());
        cboPriority.setSelectedItem(t.getPriority());
        chkOnSite.setSelected(t.isOnSite());
        txtNotes.setText("");
        stepper.setStatus(t.getStatus());
        // Only show technicians whose specialty matches this ticket's category
        fillTechnicianCombo(t.getCategory(), t.getTechnicianId());
        Technician tech = mgr.findTechnician(t.getTechnicianId());
        cboTech.setSelectedItem(tech == null ? NONE : findInCombo(tech));
        cboNext.removeAllItems();
        for (Status s : t.getStatus().allowedNext())
            if (s != Status.ASSIGNED && s != Status.CANCELLED) cboNext.addItem(s);
        lblInfo.setText("<html><b>" + t.getStatus() + "</b> | Due " + t.getDueAt().format(Ui.DT)
                + (t.isOverdue(LocalDateTime.now()) ? " | <font color='red'>OVERDUE</font>" : "")
                + "<br><i>" + friendly(t.getStatus()) + "</i>"
                + "<br><small>History:<br>" + t.getNotes().replace("\n", "<br>") + "</small></html>");
    }

    /** A plain-language hint about what to do next. */
    private String friendly(Status s) {
        return switch (s) {
            case OPEN -> "Nobody has picked this up yet. Assign a technician to get it moving.";
            case ASSIGNED -> "Assigned and ready. Move it to In Progress when work begins.";
            case IN_PROGRESS -> "Work is underway. Mark it Pending if you are waiting on something, or Resolved once it is fixed.";
            case PENDING -> "On hold. Move it back to In Progress when the wait is over.";
            case RESOLVED -> "Fixed! Close it once the requester confirms, or reopen it if the problem comes back.";
            case CLOSED -> "This ticket is closed. Nice work!";
            default -> "This ticket was cancelled.";
        };
    }

    private Object findInCombo(Technician tech) {
        for (int i = 0; i < cboTech.getItemCount(); i++) {
            Object o = cboTech.getItemAt(i);
            if (o instanceof Technician && ((Technician) o).getId().equals(tech.getId())) return o;
        }
        return NONE;
    }

    private void clearForm() {
        selected = null;
        table.clearSelection();
        txtId.setText("(auto)");
        txtRequester.setText(""); cboDept.setSelectedIndex(0); txtContact.setText(""); txtTitle.setText("");
        txtDesc.setText(""); txtNotes.setText("");
        cboCategory.setSelectedIndex(0); cboPriority.setSelectedIndex(1);
        chkOnSite.setSelected(false);
        cboTech.setSelectedIndex(0);
        cboNext.removeAllItems();
        stepper.setStatus(null);
        lblInfo.setText(" ");
    }

    private void reselect(String id) {
        for (int i = 0; i < shown.size(); i++)
            if (shown.get(i).getId().equals(id)) { table.setRowSelectionInterval(i, i); return; }
        clearForm();
    }
    
    /** Fills the technician combo with active techs whose specialty matches the given category.
 *  If category is null, shows all active technicians. Always keeps the currently assigned tech visible. */
    private void fillTechnicianCombo(Category category, String keepTechId) {
        cboTech.removeAllItems();
        cboTech.addItem(NONE);
        for (Technician t : mgr.getTechnicians()) {
            if (!t.isActive()) continue;
            // Show tech if specialty matches, or if this is the one already assigned to the ticket
            if (category == null || t.getSpecialty() == category || t.getId().equals(keepTechId)) {
                cboTech.addItem(t);
            }
        }
    }
    
    /** Reloads technician choices and the table (applies the current filters). */
    public void refresh() {
        Category matchCat = selected != null ? selected.getCategory() : null;
        String keepId = selected != null ? selected.getTechnicianId() : null;
        Object keep = cboTech.getSelectedItem();
        fillTechnicianCombo(matchCat, keepId);
        if (keep instanceof Technician) {
            cboTech.setSelectedItem(findInCombo((Technician) keep));
        } else {
            cboTech.setSelectedItem(NONE);
        }

        Status s = fStatus.getSelectedItem() instanceof Status ? (Status) fStatus.getSelectedItem() : null;
        Priority p = fPriority.getSelectedItem() instanceof Priority ? (Priority) fPriority.getSelectedItem() : null;
        Category c = fCategory.getSelectedItem() instanceof Category ? (Category) fCategory.getSelectedItem() : null;
        try {
            shown = mgr.search(txtSearch.getText(), s, p, c, Ui.parseDate(txtFrom.getText(), "'From' date"),
                    Ui.parseDate(txtTo.getText(), "'To' date"), chkOverdue.isSelected());
        } catch (ValidationException e) {
            Ui.warn(this, e.getMessage());
            return;
        }
        model.setRowCount(0);
        for (Ticket t : shown)
            model.addRow(new Object[]{t.getId(), t.getTitle(), t.getRequesterName(), t.getCategory(), t.getPriority(),
                    t.getStatus(), mgr.technicianName(t.getTechnicianId()), t.getCreatedAt().format(Ui.DT),
                    t.getDueAt().format(Ui.DT)});
    }

    /** Red text for overdue tickets, grey for finished ones. */
    private class RowRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        @Override
        public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int row, int col) {
            Component c = super.getTableCellRendererComponent(tb, v, sel, foc, row, col);
            if (!sel && row < shown.size()) {
                Ticket t = shown.get(row);
                c.setForeground(t.isOverdue(LocalDateTime.now()) ? Ui.DANGER : t.getStatus().isActive() ? Theme.current().text : Color.GRAY);
            }
            return c;
        }
    }
}
