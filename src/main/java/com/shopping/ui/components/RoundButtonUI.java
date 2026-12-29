package com.shopping.ui.components;

import java.awt.*;
import javax.swing.*;

public class RoundButtonUI extends javax.swing.plaf.basic.BasicButtonUI {
    public static javax.swing.plaf.ComponentUI createUI(JComponent c) { return new RoundButtonUI(); }

    public void installUI(JComponent c) {
        super.installUI(c);
        AbstractButton b = (AbstractButton) c;
        b.setOpaque(false);
        b.setBorderPainted(false);
        b.setRolloverEnabled(true);
    }

    public void paint(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color base = b.isEnabled() ? c.getBackground() : new Color(226, 232, 240);
        if (b.getModel().isPressed()) base = base.darker();
        Color top = b.getModel().isRollover() ? mix(base, 0.30f) : mix(base, 0.14f);
        g2.setPaint(new GradientPaint(0, 0, top, 0, c.getHeight(), base));
        g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 18, 18);
        g2.dispose();
        super.paint(g, c);
    }

    private static Color mix(Color c, float white) {
        return new Color((int) (c.getRed() + (255 - c.getRed()) * white),
            (int) (c.getGreen() + (255 - c.getGreen()) * white),
            (int) (c.getBlue() + (255 - c.getBlue()) * white));
    }
}
