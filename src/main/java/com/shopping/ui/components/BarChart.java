package com.shopping.ui.components;

import java.awt.*;
import javax.swing.*;

public class BarChart extends JPanel {
    private final String title;
    private final java.util.Map<String, Double> data = new java.util.LinkedHashMap<>();

    public BarChart(String title) {
        this.title = title;
        setBackground(UiTheme.CARD_BG);
        setBorder(UiTheme.cardBorder(10));
        setPreferredSize(new Dimension(300, 180));
    }

    public void setData(java.util.Map<String, Double> values) {
        data.clear();
        data.putAll(values);
        repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setFont(UiTheme.FONT_SUBHEADER);
        g.setColor(UiTheme.PRIMARY);
        g.drawString(title, 12, 22);
        if (data.isEmpty()) return;
        g.setFont(UiTheme.FONT_BODY.deriveFont(11f));
        double max = Math.max(1, java.util.Collections.max(data.values()));
        int slot = (getWidth() - 24) / data.size(), base = getHeight() - 24, i = 0;
        for (var e : data.entrySet()) {
            int x = 12 + slot * i++;
            int h = (int) ((base - 52) * e.getValue() / max);
            g.setColor(UiTheme.PRIMARY);
            g.fillRoundRect(x + slot / 6, base - h, slot * 2 / 3, h, 6, 6);
            g.setColor(UiTheme.TEXT_PRIMARY);
            g.drawString(String.format("%,.0f", e.getValue()), x + slot / 6, base - h - 4);
            g.drawString(e.getKey(), x + 4, base + 15);
        }
    }
}
