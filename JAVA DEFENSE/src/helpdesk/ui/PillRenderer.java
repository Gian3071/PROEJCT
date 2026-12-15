package helpdesk.ui;

import helpdesk.model.Priority;
import helpdesk.model.Status;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.TableCellRenderer;

/** Draws a Priority or Status value as a small colored rounded "pill" inside a table cell. */
public class PillRenderer extends JLabel implements TableCellRenderer {
    private static final long serialVersionUID = 1L;
    private Color pill = Ui.NEUTRAL;

    public PillRenderer() {
        setOpaque(false);
        setHorizontalAlignment(CENTER);
        setFont(getFont().deriveFont(Font.BOLD, 10.5f));
        setForeground(Color.WHITE);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int col) {
        setText(String.valueOf(value));
        setBackground(selected ? table.getSelectionBackground() : table.getBackground());
        pill = colorFor(value);
        return this;
    }

    private static Color colorFor(Object v) {
        if (v instanceof Priority priority) {
            return switch (priority) {
                case LOW -> new Color(0x5D8AA8);
                case MEDIUM -> new Color(0xD68910);
                case HIGH -> new Color(0xE0671B);
                default -> new Color(0xC0392B);
            };
        }
        if (v instanceof Status status) {
            return switch (status) {
                case OPEN -> new Color(0x2E86C1);
                case ASSIGNED -> new Color(0x8E44AD);
                case IN_PROGRESS -> new Color(0x16A085);
                case PENDING -> new Color(0xD68910);
                case RESOLVED -> new Color(0x2E7D32);
                case CLOSED -> new Color(0x7F8C8D);
                default -> new Color(0xA0A7AE);
            };
        }
        return Ui.NEUTRAL;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(pill);
        g2.fillRoundRect(4, 4, getWidth() - 8, getHeight() - 8, getHeight() - 8, getHeight() - 8);
        g2.dispose();
        super.paintComponent(g);
    }
}