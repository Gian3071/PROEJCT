package helpdesk.ui;

import helpdesk.model.*;
import helpdesk.service.TicketManager;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Add / view / update / delete technicians. */
public class TechnicianPanel extends JPanel {
    private final TicketManager mgr;
    private final JTextField txtId = new HintField("e.g. TECH-01"), txtName = new HintField("e.g. Mez Tisa"),
            txtSearch = new HintField("name, ID or specialty", 14);
    private final JComboBox<Category> cboSpec = new JComboBox<>(Category.values());
    private final JCheckBox chkActive = new JCheckBox("Active (can receive tickets)", true);
    private final DefaultTableModel model = Ui.readOnlyModel("ID", "Name", "Specialty", "Active", "Active tickets", "Total tickets");
    private final JTable table = Ui.table(model, "No technicians found. Add one using the form on the left.");
    private List<Technician> shown = new ArrayList<>();

    public TechnicianPanel(TicketManager mgr, MainFrame frame) {
        this.mgr = mgr;
        setLayout(new BorderLayout());
        add(Ui.headerBar("Technicians", () -> frame.show(MainFrame.DASH)), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Technician details"));
        Ui.addRow(form, 0, "Technician ID *", txtId);
        Ui.addRow(form, 1, "Full name *", txtName);
        Ui.addRow(form, 2, "Specialty *", cboSpec);
        Ui.addRow(form, 3, "Status", chkActive);
        JButton add = Ui.button("Add", Ui.SUCCESS), upd = Ui.button("Update", Ui.ACCENT);
        JButton del = Ui.button("Delete", Ui.DANGER), clr = Ui.button("Clear", Ui.NEUTRAL);
        JPanel btns = new JPanel(new GridLayout(2, 2, 6, 6));
        btns.add(add); btns.add(upd); btns.add(del); btns.add(clr);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = 4; g.gridwidth = 2; g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(10, 4, 4, 4);
        form.add(btns, g);
        JLabel hint = new JLabel("<html><i>ID format: TECH-01. A technician linked to tickets cannot be deleted; mark inactive instead.</i></html>");
        g.gridy = 5;
        form.add(hint, g);
        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 4));
        left.add(form, BorderLayout.NORTH);
        left.setPreferredSize(new Dimension(340, 100));
        add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new BorderLayout(0, 6));
        right.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 8));
        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Search name / ID / specialty:"));
        search.add(txtSearch);
        JButton go = Ui.button("Search", Ui.ACCENT);
        search.add(go);
        right.add(search, BorderLayout.NORTH);
        right.add(new JScrollPane(table), BorderLayout.CENTER);
        add(right, BorderLayout.CENTER);

        go.addActionListener(e -> refresh());
        txtSearch.addActionListener(e -> refresh());
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) loadSelected(); });
        clr.addActionListener(e -> clear());
        add.addActionListener(e -> Ui.guard(this, () -> {
            Technician t = mgr.addTechnician(txtId.getText(), txtName.getText(), (Category) cboSpec.getSelectedItem(), chkActive.isSelected());
            clear(); refresh();
            Ui.success(this, "Technician " + t.getId() + " added.");
        }));
        upd.addActionListener(e -> Ui.guard(this, () -> {
            mgr.updateTechnician(txtId.getText().trim().toUpperCase(), txtName.getText(), (Category) cboSpec.getSelectedItem(), chkActive.isSelected());
            refresh();
            Ui.success(this, "Technician updated.");
        }));
        del.addActionListener(e -> Ui.guard(this, () -> {
            String id = txtId.getText().trim().toUpperCase();
            if (id.isEmpty()) throw new helpdesk.service.ValidationException("Select a technician from the table first.");
            if (!Ui.confirm(this, "Delete technician " + id + "?")) return;
            mgr.deleteTechnician(id);
            clear(); refresh();
            Ui.success(this, "Technician " + id + " deleted.");
        }));
    }

    private void loadSelected() {
        int r = table.getSelectedRow();
        if (r < 0 || r >= shown.size()) return;
        Technician t = shown.get(r);
        txtId.setText(t.getId());
        txtName.setText(t.getName());
        cboSpec.setSelectedItem(t.getSpecialty());
        chkActive.setSelected(t.isActive());
    }

    private void clear() {
        txtId.setText(""); txtName.setText(""); cboSpec.setSelectedIndex(0); chkActive.setSelected(true);
        table.clearSelection();
    }

    public void refresh() {
        String q = txtSearch.getText().trim().toLowerCase();
        shown = new ArrayList<>();
        model.setRowCount(0);
        for (Technician t : mgr.getTechnicians()) {
            if (!q.isEmpty() && !(t.getId() + " " + t.getName() + " " + t.getSpecialty()).toLowerCase().contains(q)) continue;
            shown.add(t);
            model.addRow(new Object[]{t.getId(), t.getName(), t.getSpecialty(), t.isActive() ? "Yes" : "No",
                    mgr.activeCountFor(t.getId()), mgr.totalCountFor(t.getId())});
        }
    }
}
