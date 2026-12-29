package com.shopping.ui.components;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Crisp pure-Java2D vector icons (zero external assets, sharp on Windows HiDPI, no missing Unicode glyphs).
 */
public final class VectorIcons {

    public enum Type {
        BAG, STORE, CART, ORDERS, PROFILE, DASHBOARD, BOX, USERS, RECEIPT,
        CHART, SEARCH, GRID, LIST, CHECK, SHIELD, TRUCK, LOGOUT, EMPTY_CART
    }

    private VectorIcons() {
    }

    public static Icon of(Type type, int size, Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
                g2.translate(x, y);
                float s = size / 24f;
                g2.scale(s, s);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                draw(g2, type);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    private static void draw(Graphics2D g, Type type) {
        switch (type) {
            case BAG -> {
                g.draw(new RoundRectangle2D.Float(4, 7, 16, 14, 3, 3));
                g.drawArc(8, 3, 8, 8, 0, 180);
                g.drawLine(9, 12, 9, 12);
                g.drawLine(15, 12, 15, 12);
            }
            case STORE -> {
                g.drawRect(3, 10, 18, 11);
                g.drawLine(2, 10, 5, 4);
                g.drawLine(5, 4, 19, 4);
                g.drawLine(19, 4, 22, 10);
                g.drawRect(9, 14, 6, 7);
            }
            case CART, EMPTY_CART -> {
                g.drawLine(2, 4, 5, 4);
                g.drawLine(5, 4, 8, 15);
                g.drawLine(8, 15, 19, 15);
                g.drawLine(19, 15, 21, 7);
                g.drawLine(6, 7, 21, 7);
                g.fillOval(8, 18, 3, 3);
                g.fillOval(16, 18, 3, 3);
                if (type == Type.EMPTY_CART) {
                    g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g.drawLine(11, 10, 16, 10);
                }
            }
            case ORDERS, RECEIPT -> {
                g.draw(new RoundRectangle2D.Float(5, 3, 14, 18, 2, 2));
                g.drawLine(9, 8, 15, 8);
                g.drawLine(9, 12, 15, 12);
                g.drawLine(9, 16, 13, 16);
            }
            case PROFILE -> {
                g.drawOval(8, 4, 8, 8);
                g.drawArc(4, 14, 16, 12, 0, 180);
            }
            case DASHBOARD -> {
                g.draw(new RoundRectangle2D.Float(3, 3, 8, 8, 2, 2));
                g.draw(new RoundRectangle2D.Float(13, 3, 8, 5, 2, 2));
                g.draw(new RoundRectangle2D.Float(13, 10, 8, 11, 2, 2));
                g.draw(new RoundRectangle2D.Float(3, 13, 8, 8, 2, 2));
            }
            case BOX -> {
                g.drawLine(12, 3, 21, 7);
                g.drawLine(21, 7, 21, 17);
                g.drawLine(21, 17, 12, 21);
                g.drawLine(12, 21, 3, 17);
                g.drawLine(3, 17, 3, 7);
                g.drawLine(3, 7, 12, 3);
                g.drawLine(3, 7, 12, 11);
                g.drawLine(21, 7, 12, 11);
                g.drawLine(12, 11, 12, 21);
            }
            case USERS -> {
                g.drawOval(6, 5, 6, 6);
                g.drawArc(2, 13, 14, 10, 0, 180);
                g.drawArc(13, 6, 5, 5, -90, 180);
                g.drawArc(15, 13, 7, 9, 0, 90);
            }
            case CHART -> {
                g.drawLine(4, 20, 20, 20);
                g.drawLine(7, 20, 7, 13);
                g.drawLine(12, 20, 12, 7);
                g.drawLine(17, 20, 17, 10);
            }
            case SEARCH -> {
                g.drawOval(4, 4, 12, 12);
                g.drawLine(14.5f > 0 ? 15 : 15, 15, 20, 20);
            }
            case GRID -> {
                g.draw(new RoundRectangle2D.Float(3, 3, 7, 7, 1.5f, 1.5f));
                g.draw(new RoundRectangle2D.Float(14, 3, 7, 7, 1.5f, 1.5f));
                g.draw(new RoundRectangle2D.Float(3, 14, 7, 7, 1.5f, 1.5f));
                g.draw(new RoundRectangle2D.Float(14, 14, 7, 7, 1.5f, 1.5f));
            }
            case LIST -> {
                g.drawLine(8, 6, 20, 6);
                g.drawLine(8, 12, 20, 12);
                g.drawLine(8, 18, 20, 18);
                g.fillOval(4, 5, 2, 2);
                g.fillOval(4, 11, 2, 2);
                g.fillOval(4, 17, 2, 2);
            }
            case CHECK -> {
                g.drawOval(3, 3, 18, 18);
                g.drawLine(8, 12, 11, 15);
                g.drawLine(11, 15, 16, 9);
            }
            case SHIELD -> {
                g.drawPolygon(new int[]{12, 20, 18, 12, 6, 4}, new int[]{3, 6, 15, 21, 15, 6}, 6);
                g.drawLine(9, 12, 11, 14);
                g.drawLine(11, 14, 15, 9);
            }
            case TRUCK -> {
                g.drawRect(2, 6, 13, 10);
                g.drawLine(15, 9, 19, 9);
                g.drawLine(19, 9, 22, 13);
                g.drawLine(22, 13, 22, 16);
                g.drawLine(22, 16, 15, 16);
                g.fillOval(5, 16, 4, 4);
                g.fillOval(16, 16, 4, 4);
            }
            case LOGOUT -> {
                g.drawLine(9, 4, 4, 4);
                g.drawLine(4, 4, 4, 20);
                g.drawLine(4, 20, 9, 20);
                g.drawLine(10, 12, 20, 12);
                g.drawLine(16, 8, 20, 12);
                g.drawLine(16, 16, 20, 12);
            }
        }
    }
}
