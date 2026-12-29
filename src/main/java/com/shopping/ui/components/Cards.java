package com.shopping.ui.components;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

/** Shows a JTable's rows as cards. The table stays as model and selection, so existing actions keep working. */
public final class Cards {
    public static void apply(JTable table, int titleCol, int amountCol) {
        JScrollPane scroll = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, table);
        AbstractListModel<Integer> model = new AbstractListModel<>() {
            public int getSize() { return table.getRowCount(); }
            public Integer getElementAt(int i) { return i; }
            { table.getModel().addTableModelListener(e -> fireContentsChanged(this, 0, Integer.MAX_VALUE - 1)); }
        };
        int[] hover = {-1};
        JList<Integer> list = new JList<>(model) {
            public boolean getScrollableTracksViewportWidth() { return true; }
        };
        list.setSelectionModel(table.getSelectionModel());
        list.setBackground(UiTheme.BG_CANVAS);
        boolean wide = Boolean.TRUE.equals(table.getClientProperty("rows"));
        list.setLayoutOrientation(wide ? JList.VERTICAL : JList.HORIZONTAL_WRAP);
        list.setVisibleRowCount(-1);
        list.setCellRenderer((l, value, row, selected, focus) -> {
            Tile card = new Tile(colorOf(table, row), selected, row == hover[0]);
            Component cell = table.prepareRenderer(table.getCellRenderer(row, titleCol), row, titleCol);
            Icon icon = cell instanceof JLabel label ? label.getIcon() : null;
            if (icon != null) card.add(centered(new JLabel(icon)), wide ? BorderLayout.WEST : BorderLayout.NORTH);

            String accent = Tile.hex(colorOf(table, row));
            JPanel info = column();
            info.add(heading(String.valueOf(table.getValueAt(row, titleCol)),
                amountCol < 0 ? null : String.valueOf(table.getValueAt(row, amountCol)), accent));
            for (int c = 0; c < table.getColumnCount(); c++) {
                String name = table.getColumnName(c);
                if (c == titleCol || c == amountCol || name.equals("Image")) continue;
                info.add(detail(name, String.valueOf(table.getValueAt(row, c)), accent));
                info.add(Box.createVerticalStrut(4));
            }
            if (wide) {
                JPanel grid = new JPanel(new GridLayout(0, 3, 8, 4));
                grid.setOpaque(false);
                for (Component child : info.getComponents()) {
                    if (child instanceof JPanel) grid.add(child);
                }
                JPanel body = new JPanel(new BorderLayout());
                body.setOpaque(false);
                body.add(info.getComponent(0), BorderLayout.NORTH);
                body.add(grid, BorderLayout.CENTER);
                card.add(body, BorderLayout.CENTER);
            } else {
                card.add(info, BorderLayout.CENTER);
            }
            return card;
        });
        Runnable size = () -> {
            list.setFixedCellWidth(-1);
            list.setFixedCellHeight(-1);
            list.revalidate();
        };
        table.getModel().addTableModelListener(e -> SwingUtilities.invokeLater(size));
        MouseAdapter mouse = new MouseAdapter() {
            public void mouseMoved(MouseEvent e) { hover[0] = list.locationToIndex(e.getPoint()); list.repaint(); }
            public void mouseExited(MouseEvent e) { hover[0] = -1; list.repaint(); }
            public void mouseClicked(MouseEvent e) {
                for (MouseListener other : table.getMouseListeners()) other.mouseClicked(e);
            }
        };
        list.addMouseListener(mouse);
        list.addMouseMotionListener(mouse);
        scroll.setViewportView(list);
    }

    /** Colour follows the status; products follow their category. */
    public static int colorFor(String value) {
        return switch (value) {
            case "Pending" -> 4;
            case "Cancelled", "Failed", "Inactive", "Out of Stock" -> 6;
            case "Confirmed" -> 1;
            case "Shipped" -> 5;
            case "Delivered", "Paid", "Active" -> 3;
            default -> Math.floorMod(value.hashCode(), 6);
        };
    }

    private static int colorOf(JTable table, int row) {
        for (String wanted : new String[]{"Order Status", "Status", "Category", "Role"}) {
            for (int c = 0; c < table.getColumnCount(); c++) {
                if (table.getColumnName(c).equals(wanted)) return colorFor(String.valueOf(table.getValueAt(row, c)));
            }
        }
        return 0;
    }

    public static JPanel column() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    public static JLabel heading(String title, String amount, String accent) {
        JLabel label = new JLabel("<html><div style='width:160px'><b style='font-size:13px;color:" + accent + "'>"
            + safe(title) + "</b>" + (amount == null ? ""
            : "<br><b style='font-size:15px;color:#0f766e'>" + safe(amount) + "</b>") + "</div></html>");
        label.setBorder(BorderFactory.createEmptyBorder(0, 2, 8, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    /** One white rounded row: coloured heading on the left, bold value or status badge on the right. */
    public static JPanel detail(String name, String value, String accent) {
        JPanel row = new Rounded(new Color(255, 255, 255, 215));
        row.setLayout(new BorderLayout(8, 2));
        row.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 5));
        JLabel key = new JLabel(name.toUpperCase());
        key.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 10));
        key.setForeground(Color.decode(accent));
        row.add(key, BorderLayout.WEST);

        int color = switch (value) {
            case "Paid", "Delivered", "Active", "Yes" -> 0x15803D;
            case "Pending" -> 0xC2410C;
            case "Cancelled", "Failed", "Inactive", "No" -> 0xB91C1C;
            case "Confirmed", "Shipped", "Admin" -> 0x1D4ED8;
            default -> -1;
        };
        JLabel text = new JLabel(value);
        text.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        text.setForeground(color < 0 ? new Color(15, 23, 42) : Color.WHITE);
        JComponent holder = text;
        if (color >= 0) {
            holder = new Rounded(new Color(color));
            holder.setLayout(new BorderLayout());
            holder.setBorder(BorderFactory.createEmptyBorder(1, 8, 1, 8));
            holder.add(text);
        }
        row.add(holder, value.length() > 16 ? BorderLayout.SOUTH : BorderLayout.EAST);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
        row.setPreferredSize(new Dimension(230, row.getPreferredSize().height));
        return row;
    }

    private static class Rounded extends JPanel {
        private final Color fill;
        Rounded(Color fill) {
            this.fill = fill;
            setOpaque(false);
        }
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
        }
    }

    private static JLabel centered(JLabel label) {
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    /** Rounded, gradient card with a soft shadow. */
    public static class Tile extends JPanel {
        private static final int[] ACCENTS = {0x6D28D9, 0x0369A1, 0xBE185D, 0x047857, 0xB45309, 0x4338CA, 0xB91C1C};
        private final Color accent;
        private final boolean selected, hover;

        public Tile(int index, boolean selected, boolean hover) {
            super(new BorderLayout(0, 8));
            this.accent = new Color(ACCENTS[index % ACCENTS.length]);
            this.selected = selected;
            this.hover = hover;
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(18, 20, 22, 22));
        }

        public static String hex(int index) {
            return String.format("#%06x", ACCENTS[index % ACCENTS.length]);
        }

        private Color tint(float amount) {
            return new Color((int) (255 - (255 - accent.getRed()) * amount),
                (int) (255 - (255 - accent.getGreen()) * amount),
                (int) (255 - (255 - accent.getBlue()) * amount));
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 14, h = getHeight() - 14;
            g2.setColor(new Color(15, 23, 42, hover ? 50 : 25));
            g2.fillRoundRect(9, 11, w, h, 24, 24);
            g2.setPaint(new GradientPaint(0, 0, tint(hover ? 0.22f : 0.14f), w, h, tint(hover ? 0.40f : 0.30f)));
            g2.fillRoundRect(6, 6, w, h, 24, 24);
            g2.setColor(selected ? accent : tint(0.45f));
            g2.setStroke(new BasicStroke(selected ? 3f : 1f));
            g2.drawRoundRect(6, 6, w, h, 24, 24);
            g2.dispose();
        }
    }

    /** Panel that follows the scroll pane width, so cards wrap to the next line. */
    public static class Wrapping extends JPanel implements Scrollable {
        public Wrapping() {
            super(new WrapLayout(FlowLayout.LEFT, 4, 4));
        }
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    private static String safe(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;");
    }
}
