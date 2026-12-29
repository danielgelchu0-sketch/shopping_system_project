package com.shopping.ui.components;

import java.awt.*;
import javax.swing.*;

/** Rounded search fields and dropdowns. */
public final class Fields {
    static class Round extends javax.swing.border.AbstractBorder {
        public Insets getBorderInsets(Component c) { return new Insets(6, 10, 6, 10); }
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.hasFocus() ? new Color(109, 40, 217) : new Color(196, 181, 253));
            g2.setStroke(new BasicStroke(c.hasFocus() ? 2f : 1.3f));
            g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, 16, 16);
            g2.dispose();
        }
    }

    private static void keepRound(JComponent c) {
        c.addPropertyChangeListener("border", e -> {
            if (!(c.getBorder() instanceof Round)) c.setBorder(new Round());
        });
        c.setBorder(new Round());
    }

    public static class Text extends javax.swing.plaf.basic.BasicTextFieldUI {
        public static javax.swing.plaf.ComponentUI createUI(JComponent c) { return new Text(); }
        public void installUI(JComponent c) { super.installUI(c); keepRound(c); }
    }

    public static class Combo extends javax.swing.plaf.basic.BasicComboBoxUI {
        public static javax.swing.plaf.ComponentUI createUI(JComponent c) { return new Combo(); }
        public void installUI(JComponent c) { super.installUI(c); keepRound(c); c.setBackground(Color.WHITE); }
    }
}
