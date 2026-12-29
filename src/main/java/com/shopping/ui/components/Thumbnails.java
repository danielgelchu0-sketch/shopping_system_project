package com.shopping.ui.components;

import java.awt.*;
import javax.swing.*;

public final class Thumbnails {
    public static void apply(JTable table, int column, java.util.function.IntFunction<String> pathForRow) {
        table.setRowHeight(52);
        java.util.Map<String, ImageIcon> cache = new java.util.HashMap<>();
        table.getColumnModel().getColumn(column).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                    boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, false, row, col);
                setIcon(cache.computeIfAbsent(String.valueOf(pathForRow.apply(row)),
                    p -> com.shopping.util.ImageUtil.loadScaledIcon(p, 150, 140)));
                setIconTextGap(10);
                return this;
            }
        });
    }
}
