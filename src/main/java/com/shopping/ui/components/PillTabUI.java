package com.shopping.ui.components;

import java.awt.*;
import javax.swing.*;

public class PillTabUI extends javax.swing.plaf.basic.BasicTabbedPaneUI {
    public static javax.swing.plaf.ComponentUI createUI(JComponent c) { return new PillTabUI(); }

    protected void installDefaults() {
        super.installDefaults();
        tabInsets = new Insets(10, 18, 10, 18);
        selectedTabPadInsets = new Insets(0, 0, 0, 0);
        tabAreaInsets = new Insets(8, 10, 8, 10);
        contentBorderInsets = new Insets(0, 0, 0, 0);
    }

    protected void paintTabBackground(Graphics g, int place, int i, int x, int y, int w, int h, boolean selected) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color accent = Color.decode(Cards.Tile.hex(i));
        int alpha = selected ? 75 : i == getRolloverTab() ? 45 : 20;
        g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), alpha));
        g2.fillRoundRect(x + 3, y, w - 6, h, 22, 22);
        if (selected) {
            g2.setColor(accent);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(x + 4, y + 1, w - 8, h - 2, 22, 22);
        }
        g2.dispose();
    }

    protected void paintTabBorder(Graphics g, int p, int i, int x, int y, int w, int h, boolean s) { }
    protected void paintFocusIndicator(Graphics g, int p, Rectangle[] r, int i, Rectangle a, Rectangle b, boolean s) { }
    protected void paintContentBorder(Graphics g, int p, int i) { }
    protected int getTabLabelShiftY(int p, int i, boolean s) { return 0; }
}
