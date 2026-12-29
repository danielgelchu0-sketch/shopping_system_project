package com.shopping.ui.components;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableColumnModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;

/**
 * Shared visual palette, styled widget builders, table polish helpers, and dialog helpers.
 */
public final class UiTheme {
    static {
        javax.swing.UIManager.put("TextFieldUI", Fields.Text.class.getName());
        javax.swing.UIManager.put("ComboBoxUI", Fields.Combo.class.getName());
        javax.swing.UIManager.put("OptionPane.background", new javax.swing.plaf.ColorUIResource(0xF5F3FF));
        javax.swing.UIManager.put("Panel.background", new javax.swing.plaf.ColorUIResource(0xF5F3FF));
        javax.swing.UIManager.put("Button.background", new javax.swing.plaf.ColorUIResource(0xDDD6FE));
        javax.swing.UIManager.put("ButtonUI", RoundButtonUI.class.getName());
        javax.swing.UIManager.put("TabbedPaneUI", PillTabUI.class.getName());
    }


    public static final Color PRIMARY = new Color(24, 49, 83);         // Rich Navy
    public static final Color PRIMARY_LIGHT = new Color(37, 99, 235);  // Crisp Blue Accent
    public static final Color SUCCESS = new Color(16, 122, 74);        // Emerald
    public static final Color WARNING = new Color(180, 83, 9);         // Amber
    public static final Color DANGER = new Color(185, 28, 28);         // Crimson
    public static final Color BG_CANVAS = new Color(241, 245, 249);    // Cool Slate Canvas
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER_LIGHT = new Color(226, 232, 240);
    public static final Color ZEBRA_ROW = new Color(248, 250, 252);
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 21);
    public static final Font FONT_HEADER = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_SUBHEADER = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_KPI = new Font("SansSerif", Font.BOLD, 22);

    private static final StatusBadgeRenderer BADGE_RENDERER = new StatusBadgeRenderer();

    private UiTheme() {
    }

    public static Border cardBorder(int padding) {
        return BorderFactory.createCompoundBorder(
            new RoundedBorder(),
            BorderFactory.createEmptyBorder(padding, padding, padding, padding)
        );
    }

    public static JButton primaryButton(String text) {
        return styledButton(text, PRIMARY, Color.WHITE);
    }

    public static JButton accentButton(String text) {
        return styledButton(text, PRIMARY_LIGHT, Color.WHITE);
    }

    public static JButton successButton(String text) {
        return styledButton(text, SUCCESS, Color.WHITE);
    }

    public static JButton dangerButton(String text) {
        return styledButton(text, DANGER, Color.WHITE);
    }

    public static JButton secondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_SUBHEADER);
        btn.setBackground(new Color(221, 214, 254));
        btn.setForeground(TEXT_PRIMARY);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
            BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /** Subtle outlined white button designed for dark navy top navigation bars. */
    public static JButton topBarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_SUBHEADER);
        btn.setBackground(new Color(38, 68, 110));
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(148, 163, 184), 1, true),
            BorderFactory.createEmptyBorder(5, 14, 5, 14)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private static JButton styledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_SUBHEADER);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void setPlaceholder(JComponent field, String text) {
        field.putClientProperty("JTextField.placeholderText", text);
    }

    public static JPanel createKpiCard(String label, String initialValue, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(4, 6));
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(3, 0, 0, 0, accentColor),
            cardBorder(14)
        ));

        JLabel lblTitle = new JLabel(label);
        lblTitle.setFont(FONT_BODY);
        lblTitle.setForeground(TEXT_MUTED);

        JLabel lblValue = new JLabel(initialValue);
        lblValue.setFont(FONT_KPI);
        lblValue.setForeground(TEXT_PRIMARY);
        lblValue.setName("valueLabel");

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        return card;
    }

    public static void setKpiValue(JPanel kpiCard, String value) {
        for (Component c : kpiCard.getComponents()) {
            if (c instanceof JLabel lbl && "valueLabel".equals(lbl.getName())) {
                lbl.setText(value);
                return;
            }
        }
    }

    public static void styleTable(JTable table) {
        table.setUI(new HoverTableUI());
        table.setRowHeight(32);
        table.setFont(FONT_BODY);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(226, 232, 240));
        table.setIntercellSpacing(new java.awt.Dimension(8, 0));
        table.getTableHeader().setFont(FONT_SUBHEADER);
        table.getTableHeader().setBackground(new Color(241, 245, 249));
        table.getTableHeader().setForeground(TEXT_PRIMARY);
        table.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setDefaultRenderer(Object.class, zebraRenderer(SwingConstants.LEFT));
    }

    public static void alignRight(JTable table, int col) {
        if (col >= 0 && col < table.getColumnCount()) {
            table.getColumnModel().getColumn(col).setCellRenderer(zebraRenderer(SwingConstants.RIGHT));
        }
    }

    public static void alignCenter(JTable table, int col) {
        if (col >= 0 && col < table.getColumnCount()) {
            table.getColumnModel().getColumn(col).setCellRenderer(zebraRenderer(SwingConstants.CENTER));
        }
    }

    public static void applyBadgeRenderer(JTable table, int col) {
        if (col >= 0 && col < table.getColumnCount()) {
            table.getColumnModel().getColumn(col).setCellRenderer(BADGE_RENDERER);
        }
    }

    public static void setPreferredColumnWidths(JTable table, int... widths) {
        TableColumnModel cm = table.getColumnModel();
        for (int i = 0; i < widths.length && i < cm.getColumnCount(); i++) {
            cm.getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private static DefaultTableCellRenderer zebraRenderer(int alignment) {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(alignment);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (isSelected) {
                    setBackground(table.getSelectionBackground());
                    setForeground(table.getSelectionForeground());
                } else {
                    setBackground(row % 2 == 0 ? Color.WHITE : ZEBRA_ROW);
                    setForeground(TEXT_PRIMARY);
                }
                return this;
            }
        };
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showWarning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirmDelete(Component parent, String itemLabel) {
        int choice = JOptionPane.showConfirmDialog(
            parent,
            "Are you sure you want to delete " + itemLabel + "?\nThis action cannot be undone.",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        return choice == JOptionPane.YES_OPTION;
    }

    public static boolean confirmAction(Component parent, String title, String message) {
        int choice = JOptionPane.showConfirmDialog(
            parent, message, title, JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE
        );
        return choice == JOptionPane.YES_OPTION;
    }

    public static void setPadding(JComponent component, int top, int left, int bottom, int right) {
        component.setBorder(BorderFactory.createEmptyBorder(top, left, bottom, right));
    }
}
