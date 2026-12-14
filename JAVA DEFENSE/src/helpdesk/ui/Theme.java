package helpdesk.ui;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.text.JTextComponent;
import java.awt.*;

/** Color themes. White is the default. applyTo() recolors every component of a window. */
public final class Theme {
    public final String name;
    public final Color bg, field, text, border, header;

    private Theme(String name, int bg, int field, int text, int border, int header) {
        this.name = name;
        this.bg = new Color(bg);
        this.field = new Color(field);
        this.text = new Color(text);
        this.border = new Color(border);
        this.header = new Color(header);
    }

    public static final Theme WHITE = new Theme("White", 0xFFFFFF, 0xFFFFFF, 0x212529, 0xCED4DA, 0x1F4E79);
    public static final Theme GRAY = new Theme("Light Gray", 0xF1F3F5, 0xFFFFFF, 0x212529, 0xCED4DA, 0x34495E);
    public static final Theme BLUE = new Theme("Sky Blue", 0xE8F1FA, 0xFFFFFF, 0x1B2A3A, 0xB5CDE3, 0x1F4E79);
    public static final Theme MINT = new Theme("Mint Green", 0xE9F5EE, 0xFFFFFF, 0x1D3328, 0xB7D9C5, 0x1E6B52);
    public static final Theme LAVENDER = new Theme("Lavender", 0xF1ECFA, 0xFFFFFF, 0x2A2140, 0xCFC3E6, 0x5B3E96);
    public static final Theme DARK = new Theme("Dark", 0x23272E, 0x2F353F, 0xE6E6E6, 0x4A5260, 0x11161C);
    public static final Theme[] ALL = {WHITE, GRAY, BLUE, MINT, LAVENDER, DARK};

    private static Theme current = WHITE;

    public static Theme current() { return current; }
    public static void setCurrent(Theme t) { current = t; }

    @Override
    public String toString() { return name; }

    /** Recolors the whole window (content, menu bar and the defaults used by new dialogs). */
    public static void applyTo(Window w) {
        Theme t = current;
        UIManager.put("OptionPane.background", t.bg);
        UIManager.put("Panel.background", t.bg);
        UIManager.put("OptionPane.messageForeground", t.text);
        UIManager.put("Label.foreground", t.text);
        if (w instanceof RootPaneContainer) {
            Container content = ((RootPaneContainer) w).getContentPane();
            content.setBackground(t.bg);
            paint(content);
        }
        if (w instanceof JFrame && ((JFrame) w).getJMenuBar() != null) styleMenuBar(((JFrame) w).getJMenuBar());
        w.repaint();
    }

    private static void styleMenuBar(JMenuBar bar) {
        Theme t = current;
        bar.setOpaque(true);
        bar.setBackground(t.bg);
        for (int i = 0; i < bar.getMenuCount(); i++) {
            JMenu m = bar.getMenu(i);
            m.setOpaque(true);
            m.setBackground(t.bg);
            m.setForeground(t.text);
            for (Component item : m.getMenuComponents()) {
                item.setBackground(t.bg);
                item.setForeground(t.text);
            }
        }
    }

    /** Styles a popup menu (used by the theme button). */
    public static void stylePopup(JPopupMenu p) {
        p.setBackground(current.bg);
        for (Component c : p.getComponents()) {
            c.setBackground(current.bg);
            c.setForeground(current.text);
        }
    }

    private static void paint(Component c) {
        Theme t = current;
        if (c instanceof JComponent) {
            JComponent jc = (JComponent) c;
            if (jc.getClientProperty("themeSkip") != null) return;
            if ("header".equals(jc.getClientProperty("themeRole"))) { jc.setBackground(t.header); return; }
        }
        if (c instanceof RoundedButton) return;

        if (c instanceof JTable) {
            JTable tb = (JTable) c;
            tb.setBackground(t.field);
            tb.setForeground(t.text);
            tb.setGridColor(t.border);
            tb.setSelectionBackground(Ui.ACCENT);
            tb.setSelectionForeground(Color.WHITE);
            tb.getTableHeader().setBackground(t.header);
            tb.getTableHeader().setForeground(Color.WHITE);
            return;
        }
        if (c instanceof JTextComponent) {
            JTextComponent tc = (JTextComponent) c;
            tc.setBackground(tc.isEditable() ? t.field : t.bg);
            tc.setForeground(t.text);
            tc.setCaretColor(t.text);
            tc.setBorder(tc instanceof JTextField ? new RoundedBorder() : BorderFactory.createEmptyBorder(4, 6, 4, 6));
            return;
        }
        if (c instanceof JComboBox) {
            c.setBackground(t.field);
            c.setForeground(t.text);
            return;
        }
        if (c instanceof JCheckBox) {
            c.setBackground(t.bg);
            c.setForeground(t.text);
            return;
        }
        if (c instanceof JLabel) {
            c.setForeground(t.text);
            return;
        }
        if (c instanceof JScrollPane) {
            JScrollPane sp = (JScrollPane) c;
            Component view = sp.getViewport().getView();
            boolean fieldLike = view instanceof JTable || view instanceof JTextComponent;
            sp.setBackground(t.bg);
            sp.getViewport().setBackground(fieldLike ? t.field : t.bg);
            if (view instanceof JTextComponent) sp.setBorder(new RoundedBorder());
            else if (view instanceof JTable) sp.setBorder(BorderFactory.createLineBorder(t.border));
        } else if (c instanceof JPanel) {
            ((JPanel) c).setBackground(t.bg);
            if (((JPanel) c).getBorder() instanceof TitledBorder) {
                TitledBorder tb = (TitledBorder) ((JPanel) c).getBorder();
                tb.setTitleColor(t.text);
            }
        }
        if (c instanceof Container) for (Component child : ((Container) c).getComponents()) paint(child);
    }
}
