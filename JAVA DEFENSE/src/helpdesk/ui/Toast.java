package helpdesk.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/** A small friendly message that slides in at the bottom of the window and fades away by itself. */
public final class Toast {
    private static JWindow current;

    private Toast() { }

    /** Shows the message. Returns false if it could not be shown (the caller then uses a normal dialog). */
    public static boolean show(Component parent, String message, Color accent) {
        Window owner = parent instanceof Window ? (Window) parent : parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        if (owner == null || !owner.isShowing()) return false;
        try {
            if (current != null) current.dispose();
            JWindow win = new JWindow(owner);
            win.setFocusableWindowState(false);
            JPanel body = new JPanel(new BorderLayout(10, 0)) {
                private static final long serialVersionUID = 1L;
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(0x26323F));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                    g2.setColor(accent);
                    g2.fillRoundRect(0, 0, 8, getHeight(), 8, 8);
                    g2.dispose();
                }
            };
            body.setOpaque(false);
            body.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 20));
            JLabel label = new JLabel(message);
            label.setForeground(Color.WHITE);
            label.setFont(label.getFont().deriveFont(Font.BOLD, 13f));
            body.add(label, BorderLayout.CENTER);
            win.setContentPane(body);
            win.pack();
            win.setShape(new RoundRectangle2D.Float(0, 0, win.getWidth(), win.getHeight(), 22, 22));
            Point p = owner.getLocationOnScreen();
            int x = p.x + (owner.getWidth() - win.getWidth()) / 2;
            int endY = p.y + owner.getHeight() - win.getHeight() - 60;
            win.setLocation(x, endY + 24);
            current = win;
            win.setVisible(true);

            // slide up, stay, then fade out
            int[] step = {0};
            Timer anim = new Timer(20, null);
            anim.addActionListener(e -> {
                step[0]++;
                if (step[0] <= 12) win.setLocation(x, endY + 24 - (24 * step[0]) / 12);
                else if (step[0] > 130) {
                    float op = 1f - (step[0] - 130) / 15f;
                    if (op <= 0f) { anim.stop(); win.dispose(); if (current == win) current = null; }
                    else { try { win.setOpacity(op); } catch (RuntimeException ignored) { } }
                }
            });
            anim.start();
            return true;
        } catch (RuntimeException ex) {
            return false;
        }
    }
}
