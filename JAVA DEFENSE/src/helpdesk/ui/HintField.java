package helpdesk.ui;

import java.awt.*;
import javax.swing.*;

/** A text field that shows a faint example (placeholder) while it is empty. */
public class HintField extends JTextField {
    private static final long serialVersionUID = 1L;
    private final String hint;

    public HintField(String hint) { this(hint, 0); }

    public HintField(String hint, int columns) {
        super(columns);
        this.hint = hint;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (!getText().isEmpty() || hasFocus()) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        Color t = Theme.current().text;
        g2.setColor(new Color(t.getRed(), t.getGreen(), t.getBlue(), 110));
        g2.setFont(getFont().deriveFont(Font.ITALIC));
        FontMetrics fm = g2.getFontMetrics();
        Insets in = getInsets();
        g2.drawString(hint, in.left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
        g2.dispose();
    }
}