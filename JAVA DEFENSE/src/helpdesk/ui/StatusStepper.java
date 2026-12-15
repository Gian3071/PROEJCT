package helpdesk.ui;

import helpdesk.model.Status;

import javax.swing.*;
import java.awt.*;

/** A small progress tracker: Open - Assigned - In Progress - Resolved - Closed, with the current step highlighted. */
public class StatusStepper extends JComponent {
    private static final long serialVersionUID = 1L;
    private static final String[] NAMES = {"Open", "Assigned", "In Progress", "Resolved", "Closed"};
    private Status status;

    public StatusStepper() { setPreferredSize(new Dimension(380, 58)); }

    public void setStatus(Status status) {
        this.status = status;
        repaint();
    }

    private int stepIndex() {
        if (status == null) return -1;
        switch (status) {
            case OPEN:        return 0;
            case ASSIGNED:    return 1;
            case IN_PROGRESS:
            case PENDING:     return 2;
            case RESOLVED:    return 3;
            case CLOSED:      return 4;
            default:          return -1;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Theme th = Theme.current();
        int w = getWidth(), margin = 42, cy = 18, r = 9;
        FontMetrics fm;

        if (status == null || status == Status.CANCELLED) {
            g2.setFont(getFont().deriveFont(Font.ITALIC, 12f));
            fm = g2.getFontMetrics();
            String msg = status == null ? "Select a ticket to see how far along it is." : "This ticket was cancelled.";
            g2.setColor(status == null ? th.text : Ui.DANGER);
            g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, 32);
            g2.dispose();
            return;
        }

        int idx = stepIndex();
        int gap = (w - 2 * margin) / (NAMES.length - 1);
        g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < NAMES.length - 1; i++) {
            g2.setColor(i < idx ? Ui.SUCCESS : th.border);
            g2.drawLine(margin + i * gap + r, cy, margin + (i + 1) * gap - r, cy);
        }
        Color now = status == Status.PENDING ? new Color(0xD68910) : Ui.ACCENT;
        for (int i = 0; i < NAMES.length; i++) {
            int cx = margin + i * gap;
            if (i < idx || (i == idx && status == Status.CLOSED)) {
                g2.setColor(Ui.SUCCESS);
                g2.fillOval(cx - r, cy - r, 2 * r, 2 * r);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(cx - 4, cy, cx - 1, cy + 3);
                g2.drawLine(cx - 1, cy + 3, cx + 4, cy - 3);
                g2.setStroke(new BasicStroke(3f));
            } else if (i == idx) {
                g2.setColor(new Color(now.getRed(), now.getGreen(), now.getBlue(), 60));
                g2.fillOval(cx - r - 4, cy - r - 4, 2 * r + 8, 2 * r + 8);
                g2.setColor(now);
                g2.fillOval(cx - r, cy - r, 2 * r, 2 * r);
            } else {
                g2.setColor(th.bg);
                g2.fillOval(cx - r, cy - r, 2 * r, 2 * r);
                g2.setColor(th.border);
                g2.drawOval(cx - r, cy - r, 2 * r, 2 * r);
            }
            boolean current = i == idx;
            String label = current && status == Status.PENDING ? "Pending" : NAMES[i];
            g2.setFont(getFont().deriveFont(current ? Font.BOLD : Font.PLAIN, 11f));
            fm = g2.getFontMetrics();
            g2.setColor(th.text);
            g2.drawString(label, cx - fm.stringWidth(label) / 2, cy + r + 18);
        }
        g2.dispose();
    }
}
