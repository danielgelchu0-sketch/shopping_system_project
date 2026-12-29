package com.shopping.ui.components;

import java.awt.*;
import javax.swing.*;

public class RoundedBorder extends javax.swing.border.AbstractBorder {
    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        java.awt.geom.Area corners = new java.awt.geom.Area(new Rectangle(x, y, w, h));
        corners.subtract(new java.awt.geom.Area(new java.awt.geom.RoundRectangle2D.Float(x, y, w, h, 16, 16)));
        g2.setColor(UiTheme.BG_CANVAS);
        g2.fill(corners);
        g2.setColor(UiTheme.BORDER_LIGHT);
        g2.drawRoundRect(x, y, w - 1, h - 1, 16, 16);
        g2.dispose();
    }
}
