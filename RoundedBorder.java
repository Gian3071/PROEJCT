package helpdesk.ui;

import javax.swing.border.AbstractBorder;
import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;

/** Thin rounded outline for text fields and scroll panes. Highlights when the field has focus. */
public class RoundedBorder extends AbstractBorder {
    private static final long serialVersionUID = 1L;
    private static final int ARC = 12;

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        RoundRectangle2D.Float shape = new RoundRectangle2D.Float(x, y, w - 1, h - 1, ARC, ARC);
        // hide the square corners of the field behind the border
        Area corners = new Area(new Rectangle(x, y, w, h));
        corners.subtract(new Area(shape));
        Color outside = c.getParent() != null ? c.getParent().getBackground() : Theme.current().bg;
        g2.setColor(outside);
        g2.fill(corners);
        g2.setColor(c.hasFocus() ? Ui.ACCENT : Theme.current().border);
        g2.draw(shape);
        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) { return new Insets(5, 9, 5, 9); }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(5, 9, 5, 9);
        return insets;
    }
}
