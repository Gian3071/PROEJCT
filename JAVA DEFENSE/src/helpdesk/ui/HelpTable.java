package helpdesk.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;

/** A table that highlights the row under the mouse and shows a friendly message when it is empty. */
public class HelpTable extends JTable {
    private static final long serialVersionUID = 1L;
    private final String emptyMessage;
    private int hoverRow = -1;

    public HelpTable(TableModel model, String emptyMessage) {
        super(model);
        this.emptyMessage = emptyMessage;
        MouseAdapter hover = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int row = rowAtPoint(e.getPoint());
                if (row != hoverRow) { hoverRow = row; repaint(); }
            }
            @Override public void mouseExited(MouseEvent e) { hoverRow = -1; repaint(); }
        };
        addMouseMotionListener(hover);
        addMouseListener(hover);
    }

    @Override
    public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
        Component c = super.prepareRenderer(renderer, row, column);
        if (!isRowSelected(row)) {
            c.setBackground(row == hoverRow ? Ui.blend(getBackground(), Ui.ACCENT, 0.12f) : getBackground());
        }
        return c;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getRowCount() > 0) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Color t = Theme.current().text;
        g2.setColor(new Color(t.getRed(), t.getGreen(), t.getBlue(), 150));
        g2.setFont(getFont().deriveFont(Font.ITALIC, 14f));
        FontMetrics fm = g2.getFontMetrics();
        Rectangle r = getVisibleRect();
        g2.drawString(emptyMessage, r.x + (r.width - fm.stringWidth(emptyMessage)) / 2, r.y + 70);
        g2.dispose();
    }
}