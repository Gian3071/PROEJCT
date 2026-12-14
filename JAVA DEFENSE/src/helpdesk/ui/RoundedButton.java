package helpdesk.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** A flat button with rounded corners and a hover / pressed effect. */
public class RoundedButton extends JButton {
    private static final long serialVersionUID = 1L;
    private static final int ARC = 18;
    private final Color base;
    private boolean hover;

    public RoundedButton(String text, Color base) {
        super(text);
        this.base = base;
        setForeground(Color.WHITE);
        setFont(getFont().deriveFont(Font.BOLD, 12f));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setMargin(new Insets(7, 14, 7, 14));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color c = base;
        if (!isEnabled()) c = Ui.NEUTRAL;
        else if (getModel().isPressed()) c = base.darker();
        else if (hover) c = blend(base, Color.WHITE, 0.18f);
        g2.setColor(c);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
        g2.dispose();
        super.paintComponent(g); // draws the text
    }

    private static Color blend(Color a, Color b, float t) {
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }
}
