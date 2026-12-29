package com.shopping.ui.components;

import java.awt.*;
import javax.swing.*;

public class HoverTableUI extends javax.swing.plaf.basic.BasicTableUI {
    private int hover = -1;

    public void installUI(JComponent c) {
        super.installUI(c);
        java.awt.event.MouseAdapter m = new java.awt.event.MouseAdapter() {
            public void mouseMoved(java.awt.event.MouseEvent e) { set(table.rowAtPoint(e.getPoint())); }
            public void mouseExited(java.awt.event.MouseEvent e) { set(-1); }
        };
        table.addMouseListener(m);
        table.addMouseMotionListener(m);
    }

    private void set(int row) {
        if (row != hover) { hover = row; table.repaint(); }
    }

    public void paint(Graphics g, JComponent c) {
        super.paint(g, c);
        if (hover >= 0 && hover < table.getRowCount()) {
            Rectangle r = table.getCellRect(hover, 0, true);
            g.setColor(new Color(37, 99, 235, 28));
            g.fillRect(0, r.y, table.getWidth(), r.height);
        }
    }
}
