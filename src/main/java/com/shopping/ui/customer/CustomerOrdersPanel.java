package com.shopping.ui.customer;

import com.shopping.model.Order;
import com.shopping.model.OrderItem;
import com.shopping.model.Payment;
import com.shopping.model.User;
import com.shopping.service.ServiceRegistry;
import com.shopping.ui.components.AsyncTask;
import com.shopping.ui.components.ReceiptDialog;
import com.shopping.ui.components.UiTheme;
import com.shopping.util.PricingUtil;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer order history, live selected-order items breakdown, and payment records panel.
 */
public class CustomerOrdersPanel extends JPanel {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final User currentUser;
    private final Runnable onOrderCancelled;

    private final DefaultTableModel ordersModel;
    private final JTable ordersTable;
    private final DefaultTableModel itemsModel;
    private final DefaultTableModel paymentsModel;
    private final JTable paymentsTable;
    private final JLabel itemsHeader = new JLabel("Items in Selected Order");

    private List<Order> orders = new ArrayList<>();
    private List<Payment> payments = new ArrayList<>();

    public CustomerOrdersPanel(User currentUser, Runnable onOrderCancelled) {
        this.currentUser = currentUser;
        this.onOrderCancelled = onOrderCancelled;

        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.BG_CANVAS);
        UiTheme.setPadding(this, 12, 14, 12, 14);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        toolbar.setBackground(UiTheme.BG_CANVAS);

        JButton refreshBtn = UiTheme.secondaryButton("Refresh");
        refreshBtn.addActionListener(e -> refresh());
        JButton receiptBtn = UiTheme.primaryButton("View / Export Receipt");
        receiptBtn.addActionListener(e -> viewSelectedReceipt());
        JButton cancelBtn = UiTheme.dangerButton("Cancel Order");
        cancelBtn.addActionListener(e -> cancelSelectedOrder());

        toolbar.add(refreshBtn);
        toolbar.add(receiptBtn);
        toolbar.add(cancelBtn);
        add(toolbar, BorderLayout.NORTH);

        // Orders table
        String[] orderCols = {"Order ID", "Date", "Items", "Total", "Order Status", "Payment", "Ship To"};
        ordersModel = readOnlyModel(orderCols);
        ordersTable = new JTable(ordersModel);
        ordersTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(ordersTable);
        UiTheme.alignCenter(ordersTable, 0);
        UiTheme.alignCenter(ordersTable, 2);
        UiTheme.alignRight(ordersTable, 3);
        UiTheme.applyBadgeRenderer(ordersTable, 4);
        UiTheme.applyBadgeRenderer(ordersTable, 5);
        UiTheme.setPreferredColumnWidths(ordersTable, 80, 140, 80, 130, 115, 105, 220);

        ordersTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onOrderSelected();
        });
        ordersTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) viewSelectedReceipt();
            }
        });

        JPanel ordersPane = wrapCard("My Order History  (double-click any order for receipt)", ordersTable);

        // Selected Order Items quick preview
        itemsModel = readOnlyModel(new String[]{"Code", "Product", "Unit Price", "Disc %", "Qty", "Line Total"});
        JTable itemsTable = new JTable(itemsModel);
        UiTheme.styleTable(itemsTable);
        UiTheme.alignCenter(itemsTable, 0);
        UiTheme.alignRight(itemsTable, 2);
        UiTheme.alignCenter(itemsTable, 3);
        UiTheme.alignCenter(itemsTable, 4);
        UiTheme.alignRight(itemsTable, 5);
        UiTheme.setPreferredColumnWidths(itemsTable, 60, 220, 125, 60, 45, 135);
        java.util.Map<Integer, String> paths = new java.util.HashMap<>();
        com.shopping.ui.components.Thumbnails.apply(itemsTable, 1, row -> paths.computeIfAbsent(
            orders.get(ordersTable.getSelectedRow()).getItems().get(row).getProductId(), id -> {
                try {
                    return String.valueOf(com.shopping.service.ServiceRegistry.get().products()
                        .getProductById(id).getImagePath());
                } catch (RuntimeException ex) {
                    return "";
                }
            }));

        JPanel itemsPane = new JPanel(new BorderLayout(4, 6));
        itemsPane.setBackground(Color.WHITE);
        itemsPane.setBorder(UiTheme.cardBorder(10));
        itemsHeader.setFont(UiTheme.FONT_HEADER);
        itemsHeader.setForeground(UiTheme.PRIMARY);
        itemsPane.add(itemsHeader, BorderLayout.NORTH);
        itemsPane.add(new JScrollPane(itemsTable), BorderLayout.CENTER);

        // Payments table
        String[] payCols = {"Payment ID", "Order ID", "Method", "Amount", "Status", "Reference", "Paid At"};
        paymentsModel = readOnlyModel(payCols);
        paymentsTable = new JTable(paymentsModel);
        UiTheme.styleTable(paymentsTable);
        UiTheme.alignCenter(paymentsTable, 0);
        UiTheme.alignCenter(paymentsTable, 1);
        UiTheme.alignRight(paymentsTable, 3);
        UiTheme.applyBadgeRenderer(paymentsTable, 4);
        UiTheme.setPreferredColumnWidths(paymentsTable, 85, 80, 155, 135, 95, 130, 140);

        JPanel payPane = wrapCard("My Payment Records", paymentsTable);

        javax.swing.JTabbedPane bottomSplit = new javax.swing.JTabbedPane();
        bottomSplit.addTab("Order Items", itemsPane);
        bottomSplit.addTab("Payment Records", payPane);

        bottomSplit.insertTab("My Order History", null, ordersPane, null, 0);
        bottomSplit.setSelectedIndex(0);
        add(bottomSplit, BorderLayout.CENTER);
        com.shopping.ui.components.Cards.apply(ordersTable, 0, 3);
        com.shopping.ui.components.Cards.apply(itemsTable, 1, 5);
        com.shopping.ui.components.Cards.apply(paymentsTable, 0, 3);
    }

    private DefaultTableModel readOnlyModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
    }

    private JPanel wrapCard(String heading, JTable table) {
        JPanel p = new JPanel(new BorderLayout(4, 6));
        p.setBackground(Color.WHITE);
        p.setBorder(UiTheme.cardBorder(10));
        JLabel lbl = new JLabel(heading);
        lbl.setFont(UiTheme.FONT_HEADER);
        lbl.setForeground(UiTheme.PRIMARY);
        p.add(lbl, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    public void refresh() {
        AsyncTask.run(this, () -> {
            List<Order> loadedOrders = ServiceRegistry.get().orders().getOrderHistory(currentUser.getId());
            List<Payment> loadedPayments = ServiceRegistry.get().orders().getPaymentHistory(currentUser.getId());
            return new Object[]{loadedOrders, loadedPayments};
        }, data -> {
            @SuppressWarnings("unchecked")
            List<Order> oList = (List<Order>) data[0];
            @SuppressWarnings("unchecked")
            List<Payment> pList = (List<Payment>) data[1];

            orders = oList;
            payments = pList;
            ordersModel.setRowCount(0);
            for (Order o : orders) {
                String payStatus = o.getPayment() != null ? o.getPayment().getStatus().getDisplayName() : "-";
                ordersModel.addRow(new Object[]{
                    o.getCode(),
                    o.getOrderDate() != null ? o.getOrderDate().format(DATE_FMT) : "-",
                    o.getItems().size() + " item(s)",
                    PricingUtil.formatCurrency(o.getTotalCost()),
                    o.getStatus().getDisplayName(),
                    payStatus,
                    o.getShippingAddress()
                });
            }

            paymentsModel.setRowCount(0);
            for (Payment p : payments) {
                paymentsModel.addRow(new Object[]{
                    p.getCode(),
                    p.getOrderCode(),
                    p.getMethod().getDisplayName(),
                    PricingUtil.formatCurrency(p.getAmount()),
                    p.getStatus().getDisplayName(),
                    p.getReferenceCode() != null ? p.getReferenceCode() : "-",
                    p.getPaidAt() != null ? p.getPaidAt().format(DATE_FMT) : "Pending"
                });
            }

            if (!orders.isEmpty()) {
                ordersTable.setRowSelectionInterval(0, 0);
            } else {
                itemsModel.setRowCount(0);
                itemsHeader.setText("Items in Selected Order");
            }
        });
    }

    private void onOrderSelected() {
        int row = ordersTable.getSelectedRow();
        if (row < 0 || row >= orders.size()) {
            itemsModel.setRowCount(0);
            return;
        }
        Order o = orders.get(row);
        itemsHeader.setText("Items in Order " + o.getCode());
        itemsModel.setRowCount(0);
        for (OrderItem item : o.getItems()) {
            itemsModel.addRow(new Object[]{
                item.getProductCode(),
                item.getProductNameSnapshot(),
                PricingUtil.formatCurrency(item.getUnitPriceSnapshot()),
                item.getDiscountSnapshot().stripTrailingZeros().toPlainString() + "%",
                item.getQuantity(),
                PricingUtil.formatCurrency(item.getLineTotal())
            });
        }
        // Highlight matching payment row automatically
        for (int i = 0; i < payments.size(); i++) {
            if (payments.get(i).getOrderId() == o.getId()) {
                paymentsTable.setRowSelectionInterval(i, i);
                break;
            }
        }
    }

    private Order getSelectedOrder() {
        int row = ordersTable.getSelectedRow();
        if (row < 0 || row >= orders.size()) {
            UiTheme.showWarning(this, "Please select an order first.");
            return null;
        }
        return orders.get(row);
    }

    private void viewSelectedReceipt() {
        Order selected = getSelectedOrder();
        if (selected == null) return;
        new ReceiptDialog(SwingUtilities.getWindowAncestor(this), selected, ServiceRegistry.get().receipts())
            .setVisible(true);
    }

    private void cancelSelectedOrder() {
        Order selected = getSelectedOrder();
        if (selected == null) return;
        if (!selected.getStatus().canCustomerCancel()) {
            UiTheme.showWarning(this, "Only Pending or Confirmed orders can be cancelled.");
            return;
        }
        if (!UiTheme.confirmAction(this, "Cancel Order",
            "Cancel order " + selected.getCode() + "? Product stock will be restored automatically.")) {
            return;
        }
        AsyncTask.run(this, () -> ServiceRegistry.get().orders().cancelOrder(selected.getId()), cancelled -> {
            UiTheme.showInfo(this, "Order " + cancelled.getCode() + " has been cancelled.");
            refresh();
            if (onOrderCancelled != null) onOrderCancelled.run();
        });
    }
}
