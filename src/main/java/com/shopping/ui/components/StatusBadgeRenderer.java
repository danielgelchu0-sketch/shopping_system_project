package com.shopping.ui.components;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Renders color-coded rounded status pills inside JTable cells
 * (e.g. Delivered, Confirmed, Pending, Paid, Out of Stock, Low Stock, Active).
 */
public class StatusBadgeRenderer extends JLabel implements TableCellRenderer {

    private Color pillBg = new Color(229, 231, 235);
    private Color pillFg = new Color(55, 65, 81);

    public StatusBadgeRenderer() {
        setOpaque(true);
        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(new Font("SansSerif", Font.BOLD, 11));
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus,
                                                   int row, int column) {
        String text = value == null ? "-" : value.toString();
        setText(text);
        applyPalette(text);

        if (isSelected) {
            setBackground(table.getSelectionBackground());
        } else {
            setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 250, 252));
        }
        return this;
    }

    private void applyPalette(String raw) {
        String v = raw.toLowerCase();
        if (v.contains("out of stock") || v.contains("cancelled") || v.contains("failed")
            || v.equals("inactive") || v.equals("no")) {
            pillBg = new Color(254, 226, 226);
            pillFg = new Color(153, 27, 27);
        } else if (v.contains("low stock") || v.contains("pending") || v.contains("refunded")) {
            pillBg = new Color(254, 243, 199);
            pillFg = new Color(146, 64, 14);
        } else if (v.contains("delivered") || v.contains("paid") || v.contains("in stock")
            || v.equals("active") || v.equals("yes") || v.equals("uploaded")) {
            pillBg = new Color(209, 250, 229);
            pillFg = new Color(6, 95, 70);
        } else if (v.contains("confirmed") || v.contains("shipped") || v.contains("admin")) {
            pillBg = new Color(219, 234, 254);
            pillFg = new Color(30, 64, 175);
        } else {
            pillBg = new Color(241, 245, 249);
            pillFg = new Color(71, 85, 105);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRect(0, 0, getWidth(), getHeight());

        int textW = g2.getFontMetrics(getFont()).stringWidth(getText());
        int pillW = Math.min(getWidth() - 10, Math.max(58, textW + 18));
        int pillH = Math.min(getHeight() - 6, 22);
        int px = (getWidth() - pillW) / 2;
        int py = (getHeight() - pillH) / 2;

        g2.setColor(pillBg);
        g2.fillRoundRect(px, py, pillW, pillH, 12, 12);

        g2.setColor(pillFg);
        g2.setFont(getFont());
        int tx = (getWidth() - textW) / 2;
        int ty = py + ((pillH - g2.getFontMetrics().getHeight()) / 2) + g2.getFontMetrics().getAscent();
        g2.drawString(getText(), tx, ty);
        g2.dispose();
    }
}
