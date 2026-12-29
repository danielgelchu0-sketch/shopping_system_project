package com.shopping.ui.customer;

import com.shopping.config.AppConfig;
import com.shopping.model.CartItem;
import com.shopping.model.User;
import com.shopping.service.ServiceRegistry;
import com.shopping.ui.components.AsyncTask;
import com.shopping.ui.components.ReceiptDialog;
import com.shopping.ui.components.UiTheme;
import com.shopping.ui.components.VectorIcons;
import com.shopping.util.PricingUtil;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Polished Shopping Cart panel with empty-cart illustration state,
 * right-aligned Order Summary, and live Free Delivery progress bar.
 */
public class CartPanel extends JPanel {

    private static final String STATE_EMPTY = "EMPTY";
    private static final String STATE_ITEMS = "ITEMS";

    private final User currentUser;
    private final Runnable onOrderPlaced;
    private final Runnable onCartChanged;
    private final Runnable onBrowseRequested;

    private final CardLayout stateLayout = new CardLayout();
    private final JPanel mainArea = new JPanel(stateLayout);
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
    private List<CartItem> items = new ArrayList<>();

    private final JLabel subtotalLbl = new JLabel("ETB 0.00", SwingConstants.RIGHT);
    private final JLabel discountLbl = new JLabel("-ETB 0.00", SwingConstants.RIGHT);
    private final JLabel vatLbl = new JLabel("ETB 0.00", SwingConstants.RIGHT);
    private final JLabel deliveryLbl = new JLabel("ETB 0.00", SwingConstants.RIGHT);
    private final JLabel totalLbl = new JLabel("ETB 0.00", SwingConstants.RIGHT);
    private final JProgressBar freeDeliveryBar = new JProgressBar(0, 100);
    private final JLabel freeDeliveryHint = new JLabel(" ");
    private final JButton checkoutBtn = UiTheme.successButton("Proceed to Checkout");

    public CartPanel(User currentUser, Runnable onOrderPlaced,
                     Runnable onCartChanged, Runnable onBrowseRequested) {
        this.currentUser = currentUser;
        loadSelection();
        this.onOrderPlaced = onOrderPlaced;
        this.onCartChanged = onCartChanged;
        this.onBrowseRequested = onBrowseRequested;

        setLayout(new BorderLayout(14, 10));
        setBackground(UiTheme.BG_CANVAS);
        UiTheme.setPadding(this, 14, 14, 14, 14);

        // Cart table
        String[] cols = {"Code", "Product", "Category", "Unit Price", "Disc %", "Qty", "In Stock", "Line Total"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(table);
        UiTheme.alignCenter(table, 0);
        UiTheme.alignRight(table, 3);
        UiTheme.alignCenter(table, 4);
        UiTheme.alignCenter(table, 5);
        UiTheme.alignCenter(table, 6);
        UiTheme.alignRight(table, 7);
        UiTheme.setPreferredColumnWidths(table, 65, 260, 110, 140, 65, 55, 75, 140);

        // Product thumbnail beside the name
        table.setRowHeight(68);
        java.util.Map<String, javax.swing.ImageIcon> thumbs = new java.util.HashMap<>();
        table.getColumnModel().getColumn(1).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, false, row, col);
                setIcon(row < items.size() ? thumbs.computeIfAbsent(
                    String.valueOf(items.get(row).getImagePath()),
                    path -> com.shopping.util.ImageUtil.loadScaledIcon(path, 150, 140)) : null);
                setIconTextGap(12);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(UiTheme.cardBorder(2));

        JPanel itemsView = new JPanel(new BorderLayout(0, 8));
        itemsView.setBackground(UiTheme.BG_CANVAS);
        itemsView.add(scroll, BorderLayout.CENTER);

        actionBar.setBackground(UiTheme.BG_CANVAS);
        JButton updateQtyBtn = UiTheme.primaryButton("Update Quantity");
        updateQtyBtn.addActionListener(e -> handleUpdateQuantity());
        JButton removeBtn = UiTheme.dangerButton("Remove Selected");
        removeButton = removeBtn;
        removeBtn.addActionListener(e -> handleRemoveItem());
        JButton clearBtn = UiTheme.secondaryButton("Clear Cart");
        clearBtn.addActionListener(e -> handleClearCart());
        JButton minusBtn = UiTheme.secondaryButton("\u2212");
        minusBtn.addActionListener(e -> changeQuantity(-1));
        JButton plusBtn = UiTheme.secondaryButton("+");
        plusBtn.addActionListener(e -> changeQuantity(1));
        actionBar.add(clearBtn);
        selectAll.setOpaque(false);
        selectAll.addActionListener(e -> {
            unticked.clear();
            if (!selectAll.isSelected()) items.forEach(ci -> unticked.add(ci.getProductId()));
            saveSelection();
            refresh();
        });
        actionBar.add(selectAll, 0);
        itemsView.add(actionBar, BorderLayout.SOUTH);

        mainArea.add(buildEmptyState(), STATE_EMPTY);
        mainArea.add(itemsView, STATE_ITEMS);
        add(mainArea, BorderLayout.CENTER);

        add(buildSummaryCard(), BorderLayout.EAST);
        stateLayout.show(mainArea, STATE_EMPTY);
    }

    private JPanel buildEmptyState() {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(Color.WHITE);
        wrap.setBorder(UiTheme.cardBorder(30));

        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(Color.WHITE);

        JLabel icon = new JLabel(VectorIcons.of(VectorIcons.Type.EMPTY_CART, 64, new Color(148, 163, 184)));
        icon.setAlignmentX(CENTER_ALIGNMENT);

        JLabel title = new JLabel("Your cart is empty");
        title.setFont(new Font("SansSerif", Font.BOLD, 19));
        title.setForeground(UiTheme.TEXT_PRIMARY);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Browse our catalog to add products and unlock free delivery over ETB 5,000.");
        sub.setFont(UiTheme.FONT_BODY);
        sub.setForeground(UiTheme.TEXT_MUTED);
        sub.setAlignmentX(CENTER_ALIGNMENT);

        JButton shopBtn = UiTheme.primaryButton("Browse Products");
        shopBtn.setAlignmentX(CENTER_ALIGNMENT);
        shopBtn.setPreferredSize(new Dimension(170, 38));
        shopBtn.addActionListener(e -> {
            if (onBrowseRequested != null) onBrowseRequested.run();
        });

        inner.add(icon);
        inner.add(Box.createVerticalStrut(14));
        inner.add(title);
        inner.add(Box.createVerticalStrut(6));
        inner.add(sub);
        inner.add(Box.createVerticalStrut(18));
        inner.add(shopBtn);

        wrap.add(inner);
        return wrap;
    }

    private JPanel buildSummaryCard() {
        JPanel summary = new com.shopping.ui.components.Cards.Tile(0, false, false);
        summary.setLayout(new BoxLayout(summary, BoxLayout.Y_AXIS));
        summary.setBackground(Color.WHITE);
        summary.setBorder(javax.swing.BorderFactory.createEmptyBorder(24, 24, 28, 28));
        summary.setPreferredSize(new Dimension(318, 400));

        JLabel header = new JLabel("Order Summary");
        header.setFont(new Font("SansSerif", Font.BOLD, 17));
        header.setForeground(UiTheme.PRIMARY);
        header.setAlignmentX(LEFT_ALIGNMENT);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setBackground(Color.WHITE);
        grid.setAlignmentX(LEFT_ALIGNMENT);
        grid.setMaximumSize(new Dimension(280, 175));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 0, 6, 0);
        gc.fill = GridBagConstraints.HORIZONTAL;

        discountLbl.setForeground(UiTheme.SUCCESS);
        totalLbl.setFont(new Font("SansSerif", Font.BOLD, 16));
        totalLbl.setForeground(UiTheme.PRIMARY);

        addSummaryRow(grid, gc, 0, "Subtotal", subtotalLbl, false);
        addSummaryRow(grid, gc, 1, "Discounts", discountLbl, false);
        addSummaryRow(grid, gc, 2, "VAT (15%)", vatLbl, false);
        addSummaryRow(grid, gc, 3, "Delivery Fee", deliveryLbl, false);

        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 2;
        grid.add(new JSeparator(), gc);
        gc.gridwidth = 1;
        addSummaryRow(grid, gc, 5, "Grand Total", totalLbl, true);

        // Live Free Delivery Progress Bar
        freeDeliveryBar.setStringPainted(false);
        freeDeliveryBar.setPreferredSize(new Dimension(276, 8));
        freeDeliveryBar.setMaximumSize(new Dimension(276, 8));
        freeDeliveryBar.setForeground(UiTheme.PRIMARY_LIGHT);
        freeDeliveryBar.setAlignmentX(LEFT_ALIGNMENT);

        freeDeliveryHint.setFont(new Font("SansSerif", Font.PLAIN, 11));
        freeDeliveryHint.setForeground(UiTheme.TEXT_MUTED);
        freeDeliveryHint.setAlignmentX(LEFT_ALIGNMENT);

        JPanel deliveryBox = new JPanel();
        deliveryBox.setLayout(new BoxLayout(deliveryBox, BoxLayout.Y_AXIS));
        deliveryBox.setBackground(UiTheme.ZEBRA_ROW);
        deliveryBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UiTheme.BORDER_LIGHT, 1, true),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        deliveryBox.setAlignmentX(LEFT_ALIGNMENT);
        deliveryBox.setMaximumSize(new Dimension(280, 64));
        deliveryBox.add(freeDeliveryHint);
        deliveryBox.add(Box.createVerticalStrut(6));
        deliveryBox.add(freeDeliveryBar);

        checkoutBtn.setAlignmentX(LEFT_ALIGNMENT);
        checkoutBtn.setMaximumSize(new Dimension(280, 42));
        checkoutBtn.setPreferredSize(new Dimension(280, 42));
        checkoutBtn.setEnabled(false);
        checkoutBtn.addActionListener(e -> openCheckout());

        summary.add(header);
        summary.add(Box.createVerticalStrut(16));
        summary.add(grid);
        summary.add(Box.createVerticalStrut(16));
        summary.add(deliveryBox);
        summary.add(Box.createVerticalStrut(18));
        summary.add(checkoutBtn);
        summary.add(Box.createVerticalGlue());

        updateDeliveryProgress(BigDecimal.ZERO);
        for (java.awt.Component c : summary.getComponents()) {
            if (c instanceof JPanel p) p.setOpaque(false);
        }
        return summary;
    }

    private void addSummaryRow(JPanel p, GridBagConstraints gc, int row, String label, JLabel valueLbl, boolean bold) {
        gc.gridx = 0; gc.gridy = row; gc.weightx = 0.5;
        JLabel l = new JLabel(label);
        l.setFont(bold ? UiTheme.FONT_SUBHEADER : UiTheme.FONT_BODY);
        l.setForeground(bold ? UiTheme.TEXT_PRIMARY : UiTheme.TEXT_MUTED);
        p.add(l, gc);
        gc.gridx = 1; gc.weightx = 0.5;
        if (!bold) valueLbl.setFont(UiTheme.FONT_BODY);
        p.add(valueLbl, gc);
    }

    private void updateDeliveryProgress(BigDecimal taxableAmount) {
        BigDecimal threshold = AppConfig.FREE_DELIVERY_THRESHOLD;
        if (taxableAmount.compareTo(BigDecimal.ZERO) <= 0) {
            freeDeliveryBar.setValue(0);
            freeDeliveryBar.setForeground(UiTheme.PRIMARY_LIGHT);
            freeDeliveryHint.setForeground(UiTheme.TEXT_MUTED);
            freeDeliveryHint.setText("Free delivery on orders >= " + PricingUtil.formatCurrency(threshold));
        } else if (taxableAmount.compareTo(threshold) >= 0) {
            freeDeliveryBar.setValue(100);
            freeDeliveryBar.setForeground(UiTheme.SUCCESS);
            freeDeliveryHint.setForeground(UiTheme.SUCCESS);
            freeDeliveryHint.setText("Free delivery unlocked on this order!");
        } else {
            BigDecimal remaining = threshold.subtract(taxableAmount);
            int pct = Math.min(99, taxableAmount.multiply(BigDecimal.valueOf(100))
                .divide(threshold, 0, java.math.RoundingMode.DOWN).intValue());
            freeDeliveryBar.setValue(pct);
            freeDeliveryBar.setForeground(UiTheme.PRIMARY_LIGHT);
            freeDeliveryHint.setForeground(UiTheme.TEXT_PRIMARY);
            freeDeliveryHint.setText("Add " + PricingUtil.formatCurrency(remaining) + " more for FREE delivery");
        }
    }

    public void refresh() {
        AsyncTask.run(this, () -> ServiceRegistry.get().cart().getCartItems(currentUser.getId()), loaded -> {
            items = loaded;
            int keep = table.getSelectedRow();
            tableModel.setRowCount(0);
            for (CartItem ci : items) {
                tableModel.addRow(new Object[]{
                    ci.getProductCode(),
                    ci.getProductName(),
                    ci.getCategoryName(),
                    PricingUtil.formatCurrency(ci.getUnitPrice()),
                    ci.getDiscountPercent().compareTo(BigDecimal.ZERO) > 0
                        ? ci.getDiscountPercent().stripTrailingZeros().toPlainString() + "%" : "-",
                    ci.getQuantity(),
                    ci.getAvailableStock(),
                    PricingUtil.formatCurrency(ci.getLineTotal())
                });
            }
            if (keep >= 0 && keep < items.size()) table.setRowSelectionInterval(keep, keep);
            var totals = PricingUtil.calculateOrderTotals(chosen().stream().map(CartItem::toPricedLine).toList());
            subtotalLbl.setText(PricingUtil.formatCurrency(totals.subtotal()));
            discountLbl.setText("-" + PricingUtil.formatCurrency(totals.discountTotal()));
            vatLbl.setText(PricingUtil.formatCurrency(totals.taxAmount()));
            deliveryLbl.setText(totals.deliveryFee().compareTo(BigDecimal.ZERO) == 0 && !items.isEmpty()
                ? "FREE" : PricingUtil.formatCurrency(totals.deliveryFee()));
            deliveryLbl.setForeground(totals.deliveryFee().compareTo(BigDecimal.ZERO) == 0 && !items.isEmpty()
                ? UiTheme.SUCCESS : UiTheme.TEXT_PRIMARY);
            totalLbl.setText(PricingUtil.formatCurrency(totals.totalCost()));
            updateDeliveryProgress(totals.taxableAmount());

            boolean hasItems = !items.isEmpty();
            if (chosen().isEmpty()) {
                deliveryLbl.setText("-");
                totalLbl.setText(PricingUtil.formatCurrency(BigDecimal.ZERO));
            }
            renderCards();
            stateLayout.show(mainArea, hasItems ? STATE_ITEMS : STATE_EMPTY);
            checkoutBtn.setEnabled(!chosen().isEmpty());
            if (onCartChanged != null) onCartChanged.run();
        });
    }

    private CartItem getSelectedItem() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= items.size()) {
            UiTheme.showWarning(this, "Please select an item from the cart first.");
            return null;
        }
        return items.get(row);
    }

    private final java.util.Set<Integer> unticked = new java.util.HashSet<>();

    private java.util.List<CartItem> chosen() {
        return items.stream().filter(ci -> !unticked.contains(ci.getProductId())).toList();
    }

    private void preview(String code) {
        ServiceRegistry.get().products()
            .searchProducts(code, null, null, null, false, com.shopping.model.ProductSort.values()[0], false)
            .stream().filter(p -> p.getCode().equals(code)).findFirst()
            .ifPresent(p -> new com.shopping.ui.components.ProductDetailDialog(
                SwingUtilities.getWindowAncestor(this), p, (product, qty) -> AsyncTask.run(this, () -> {
                    ServiceRegistry.get().cart().addToCart(currentUser.getId(), product.getId(), qty);
                    return Boolean.TRUE;
                }, ok -> refresh())).setVisible(true));
    }

    private final javax.swing.JCheckBox selectAll = new javax.swing.JCheckBox("Select all");

    private String selectionKey() {
        return "unticked_" + currentUser.getCode();
    }

    private void loadSelection() {
        String saved = java.util.prefs.Preferences.userNodeForPackage(CartPanel.class).get(selectionKey(), "");
        for (String id : saved.split(",")) {
            if (!id.isBlank()) unticked.add(Integer.parseInt(id));
        }
    }

    private void saveSelection() {
        java.util.prefs.Preferences.userNodeForPackage(CartPanel.class).put(selectionKey(),
            unticked.stream().map(String::valueOf).collect(java.util.stream.Collectors.joining(",")));
    }

    private void renderCards() {
        javax.swing.JScrollPane scroll = (javax.swing.JScrollPane)
            SwingUtilities.getAncestorOfClass(javax.swing.JScrollPane.class, table);
        if (scroll != null) {
            cards.setBackground(UiTheme.BG_CANVAS);
            scroll.setViewportView(cards);
            cardScroll = scroll;
        }
        if (cardScroll == null) return;
        cards.removeAll();
        if (unticked.retainAll(items.stream().map(CartItem::getProductId).toList())) saveSelection();
        selectAll.setSelected(!items.isEmpty() && unticked.isEmpty());
        for (int i = 0; i < items.size(); i++) {
            CartItem ci = items.get(i);
            int row = i;
            JPanel card = new com.shopping.ui.components.Cards.Tile(com.shopping.ui.components.Cards.colorFor(ci.getCategoryName()), !unticked.contains(ci.getProductId()), false);
            String accent = com.shopping.ui.components.Cards.Tile.hex(com.shopping.ui.components.Cards.colorFor(ci.getCategoryName()));

            javax.swing.JCheckBox tick = new javax.swing.JCheckBox();
            tick.setOpaque(false);
            tick.setSelected(!unticked.contains(ci.getProductId()));
            tick.addActionListener(e -> {
                if (tick.isSelected()) unticked.remove(ci.getProductId());
                else unticked.add(ci.getProductId());
                saveSelection();
                refresh();
            });
            JPanel top = new JPanel(new java.awt.BorderLayout());
            top.setOpaque(false);
            top.add(tick, java.awt.BorderLayout.WEST);
            top.add(new javax.swing.JLabel(com.shopping.util.ImageUtil.loadScaledIcon(ci.getImagePath(), 150, 140)),
                java.awt.BorderLayout.CENTER);
            card.add(top, java.awt.BorderLayout.NORTH);

            JPanel info = com.shopping.ui.components.Cards.column();
            info.add(com.shopping.ui.components.Cards.heading(ci.getProductName(),
                String.valueOf(table.getValueAt(row, 7)), accent));
            String[][] details = {{"Price", String.valueOf(table.getValueAt(row, 3))},
                {"Discount", String.valueOf(table.getValueAt(row, 4))},
                {"In stock", String.valueOf(ci.getAvailableStock())}, {"Category", ci.getCategoryName()}};
            for (String[] d : details) {
                info.add(com.shopping.ui.components.Cards.detail(d[0], d[1], accent));
                info.add(javax.swing.Box.createVerticalStrut(4));
            }
            card.add(info, java.awt.BorderLayout.CENTER);
            info.setToolTipText("Click for product details");
            info.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            String code = String.valueOf(table.getValueAt(row, 0));
            info.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) { preview(code); }
            });

            JPanel right = new JPanel(new com.shopping.ui.components.WrapLayout(java.awt.FlowLayout.CENTER, 4, 4));
            right.setOpaque(false);
            JButton minus = UiTheme.secondaryButton("\u2212");
            minus.addActionListener(e -> { table.setRowSelectionInterval(row, row); changeQuantity(-1); });
            JButton plus = UiTheme.secondaryButton("+");
            plus.addActionListener(e -> { table.setRowSelectionInterval(row, row); changeQuantity(1); });
            JButton qty = UiTheme.secondaryButton(String.valueOf(ci.getQuantity()));
            qty.setToolTipText("Type a quantity");
            qty.addActionListener(e -> { table.setRowSelectionInterval(row, row); handleUpdateQuantity(); });
            JButton remove = UiTheme.dangerButton("Remove");
            remove.addActionListener(e -> { table.setRowSelectionInterval(row, row); removeButton.doClick(); });
            right.add(minus);
            right.add(qty);
            right.add(plus);
            right.add(remove);
            right.setPreferredSize(new java.awt.Dimension(200, 92));
            card.add(right, java.awt.BorderLayout.SOUTH);
            cards.add(card);
        }
        cards.revalidate();
        cards.repaint();
    }

    private final JPanel cards = new com.shopping.ui.components.Cards.Wrapping();
    private javax.swing.JScrollPane cardScroll;
    private JButton removeButton;

    private void changeQuantity(int delta) {
        CartItem selected = getSelectedItem();
        if (selected == null) return;
        int qty = selected.getQuantity() + delta;
        if (qty < 1 || qty > selected.getAvailableStock()) return;
        AsyncTask.run(this, () -> {
            ServiceRegistry.get().cart().updateQuantity(currentUser.getId(), selected.getProductId(), qty);
            return Boolean.TRUE;
        }, ok -> refresh());
    }

    private void handleUpdateQuantity() {
        CartItem selected = getSelectedItem();
        if (selected == null) return;
        if (selected.getAvailableStock() <= 0) {
            UiTheme.showWarning(this, "'" + selected.getProductName()
                + "' is currently out of stock. Please remove it from your cart.");
            return;
        }
        int maxStock = selected.getAvailableStock();
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(
            Math.min(selected.getQuantity(), maxStock), 1, maxStock, 1));
        int result = JOptionPane.showConfirmDialog(
            this, spinner, "Update Quantity for " + selected.getProductName(),
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            int newQty = (int) spinner.getValue();
            AsyncTask.run(this, () -> {
                ServiceRegistry.get().cart().updateQuantity(currentUser.getId(), selected.getProductId(), newQty);
                return Boolean.TRUE;
            }, ok -> refresh());
        }
    }

    private void handleRemoveItem() {
        CartItem selected = getSelectedItem();
        if (selected == null) return;
        if (!UiTheme.confirmDelete(this, "'" + selected.getProductName() + "' from your cart")) {
            return;
        }
        AsyncTask.run(this, () -> {
            ServiceRegistry.get().cart().removeFromCart(currentUser.getId(), selected.getProductId());
            return Boolean.TRUE;
        }, ok -> refresh());
    }

    private void handleClearCart() {
        if (items.isEmpty()) return;
        if (!UiTheme.confirmDelete(this, "all items from your cart")) {
            return;
        }
        AsyncTask.run(this, () -> {
            ServiceRegistry.get().cart().clearCart(currentUser.getId());
            return Boolean.TRUE;
        }, ok -> refresh());
    }

    private void openCheckout() {
        if (chosen().isEmpty()) return;
        var totals = PricingUtil.calculateOrderTotals(chosen().stream().map(CartItem::toPricedLine).toList());
        CheckoutDialog dialog = new CheckoutDialog(
            SwingUtilities.getWindowAncestor(this), currentUser, totals, order -> {
                refresh();
                if (onOrderPlaced != null) onOrderPlaced.run();
                new ReceiptDialog(SwingUtilities.getWindowAncestor(this), order, ServiceRegistry.get().receipts())
                    .setVisible(true);
            });
        dialog.onlyProductIds = chosen().stream().map(CartItem::getProductId)
            .collect(java.util.stream.Collectors.toSet());
        dialog.setVisible(true);
    }
}
