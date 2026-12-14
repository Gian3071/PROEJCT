package helpdesk.ui;

import javax.swing.*;
import java.awt.*;

/** A panel with a rounded, solid-color background (used for the dashboard cards). Ignores theme changes. */
public class RoundedPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final Color fill;

    public RoundedPanel(LayoutManager layout, Color fill) {
        super(layout);
        this.fill = fill;
        setOpaque(false);
        putClientProperty("themeSkip", Boolean.TRUE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 24, 24);
        g2.dispose();
        super.paintComponent(g);
    }
}
