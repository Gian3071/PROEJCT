package helpdesk.ui;

import helpdesk.service.ValidationException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Shared look-and-feel helpers and message dialogs. */
public final class Ui {
    public static final Color PRIMARY = new Color(0x1F4E79);
    public static final Color ACCENT = new Color(0x2E86C1);
    public static final Color SUCCESS = new Color(0x2E7D32);
    public static final Color DANGER = new Color(0xC0392B);
    public static final Color NEUTRAL = new Color(0x6C757D);
    public static final Color BG = new Color(0xF4F6F8);
    public static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Ui() { }

    /** An action that may throw ValidationException. */
    public interface Action { void run() throws ValidationException; }

    /** Runs an action; shows a warning for rule violations and an error for anything unexpected. */
    public static void guard(Component parent, Action action) {
        try {
            action.run();
        } catch (ValidationException e) {
            warn(parent, e.getMessage());
        } catch (RuntimeException e) {
            error(parent, "Unexpected problem: " + e.getMessage());
        }
    }

    public static void success(Component p, String msg) { JOptionPane.showMessageDialog(p, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
    public static void warn(Component p, String msg) { JOptionPane.showMessageDialog(p, msg, "Warning", JOptionPane.WARNING_MESSAGE); }
    public static void error(Component p, String msg) { JOptionPane.showMessageDialog(p, msg, "Error", JOptionPane.ERROR_MESSAGE); }
    public static boolean confirm(Component p, String msg) {
        return JOptionPane.showConfirmDialog(p, msg, "Please confirm", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static JButton button(String text, Color bg) { return new RoundedButton(text, bg); }

    public static JPanel headerBar(String title, Runnable onBack) {
        JPanel bar = new JPanel(new BorderLayout());
        bar.putClientProperty("themeRole", "header");
        bar.setBackground(Theme.current().header);
        bar.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JLabel l = new JLabel(title);
        l.setForeground(Color.WHITE);
        l.setFont(l.getFont().deriveFont(Font.BOLD, 19f));
        bar.add(l, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JButton themeBtn = button("Theme \u25BE", NEUTRAL);
        themeBtn.addActionListener(e -> showThemeMenu(themeBtn));
        right.add(themeBtn);
        if (onBack != null) {
            JButton back = button("< Back to Dashboard", ACCENT);
            back.addActionListener(e -> onBack.run());
            right.add(back);
        }
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    /** Drop-down list of themes; choosing one recolors the whole window. */
    private static void showThemeMenu(JButton source) {
        JPopupMenu menu = new JPopupMenu();
        ButtonGroup group = new ButtonGroup();
        for (Theme t : Theme.ALL) {
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(t.name, t == Theme.current());
            item.addActionListener(e -> {
                Theme.setCurrent(t);
                Theme.applyTo(SwingUtilities.getWindowAncestor(source));
            });
            group.add(item);
            menu.add(item);
        }
        Theme.stylePopup(menu);
        menu.show(source, 0, source.getHeight());
    }

    /** Call once before creating any window: Metal look and feel with a cleaner font. */
    public static void setupLookAndFeel() {
        System.setProperty("swing.boldMetal", "false");
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) { }
        Font base = new Font("Segoe UI", Font.PLAIN, 13);
        java.util.Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object k = keys.nextElement();
            if (UIManager.get(k) instanceof javax.swing.plaf.FontUIResource)
                UIManager.put(k, new javax.swing.plaf.FontUIResource(base));
        }
    }

    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(26);
        t.setShowVerticalLines(false);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setFont(t.getTableHeader().getFont().deriveFont(Font.BOLD));
        return t;
    }

    public static DefaultTableModel readOnlyModel(String... cols) {
        return new DefaultTableModel(cols, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    /** Adds "label: field" as one row of a GridBagLayout form. */
    public static void addRow(JPanel form, int row, String label, JComponent field) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = row; g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(3, 4, 3, 6);
        form.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1; g.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, g);
    }

    /** Empty text means "no date". Anything else must be yyyy-MM-dd. */
    public static LocalDate parseDate(String text, String fieldName) throws ValidationException {
        if (text == null || text.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new ValidationException(fieldName + " is not a valid date. Use yyyy-MM-dd (example: 2026-12-11).");
        }
    }

    public static JTextArea area(int rows) {
        JTextArea a = new JTextArea(rows, 20);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        return a;
    }
}
