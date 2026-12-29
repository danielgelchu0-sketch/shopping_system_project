package com.shopping.ui.admin;

import com.shopping.model.Order;
import com.shopping.model.OrderSort;
import com.shopping.model.OrderStatus;
import com.shopping.model.Payment;
import com.shopping.model.PaymentStatus;
import com.shopping.service.ServiceRegistry;
import com.shopping.ui.components.AsyncTask;
import com.shopping.ui.components.ReceiptDialog;
import com.shopping.ui.components.UiTheme;
import com.shopping.ui.components.WrapLayout;
import com.shopping.util.PricingUtil;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Admin Order & Payment management panel with filtering, sorting, atomic status transitions,
 * payment status updates, receipt viewing, and confirmed deletion.
 */
public class OrderMgmtPanel extends JPanel {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Runnable onDataChanged;

    private final JTextField searchField = new JTextField(14);
    private final JComboBox<String> statusFilter = new JComboBox<>(
        new String[]{"All Statuses", "PENDING", "CONFIRMED", "SHIPPED", "DELIVERED", "CANCELLED"});
    private final JComboBox<OrderSort> sortBox = new JComboBox<>(OrderSort.values());
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Order> orders = new ArrayList<>();

    public OrderMgmtPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;

        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.BG_CANVAS);
        UiTheme.setPadding(this, 12, 12, 12, 12);

        JPanel toolbar = new JPanel(new WrapLayout(FlowLayout.LEFT, 8, 6));
        toolbar.setBackground(UiTheme.CARD_BG);
        toolbar.setBorder(UiTheme.cardBorder(4));

        UiTheme.setPlaceholder(searchField, "Order or customer...");
        toolbar.add(new JLabel("Search:"));
        toolbar.add(searchField);
        toolbar.add(statusFilter);
        toolbar.add(sortBox);

        JButton filterBtn = UiTheme.primaryButton("Filter");
        filterBtn.addActionListener(e -> refresh());
        JButton statusBtn = UiTheme.successButton("Update Status");
        statusBtn.addActionListener(e -> updateSelectedStatus());
        JButton payBtn = UiTheme.secondaryButton("Update Payment");
        payBtn.addActionListener(e -> updateSelectedPayment());
        JButton receiptBtn = UiTheme.secondaryButton("View Receipt");
        receiptBtn.addActionListener(e -> viewReceipt());
        JButton deleteBtn = UiTheme.dangerButton("Delete");
        deleteBtn.addActionListener(e -> deleteSelected());

        toolbar.add(filterBtn);
        toolbar.add(statusBtn);
        toolbar.add(payBtn);
        toolbar.add(receiptBtn);
        toolbar.add(deleteBtn);
        add(toolbar, BorderLayout.NORTH);

        String[] cols = {"Order ID", "Date", "Customer", "Items", "Total", "Order Status", "Payment Method", "Payment Status"};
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
        UiTheme.alignCenter(table, 3);
        UiTheme.alignRight(table, 4);
        UiTheme.applyBadgeRenderer(table, 5);
        UiTheme.applyBadgeRenderer(table, 7);
        UiTheme.setPreferredColumnWidths(table, 75, 130, 175, 55, 125, 115, 150, 115);
        add(new JScrollPane(table), BorderLayout.CENTER);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                toolbar.revalidate();
            }
        });

        searchField.addActionListener(e -> refresh());
        statusFilter.addActionListener(e -> refresh());
        sortBox.addActionListener(e -> refresh());
        com.shopping.ui.components.Cards.apply(table, 2, 4);
    }

    public void refresh() {
        String kw = searchField.getText().trim();
        String s = (String) statusFilter.getSelectedItem();
        OrderStatus filter = "All Statuses".equals(s) ? null : OrderStatus.fromDb(s);
        OrderSort sort = (OrderSort) sortBox.getSelectedItem();

        AsyncTask.run(this, () -> ServiceRegistry.get().orders().searchOrders(kw, filter, sort), list -> {
            orders = list;
            tableModel.setRowCount(0);
            for (Order o : list) {
                Payment p = o.getPayment();
                tableModel.addRow(new Object[]{
                    o.getCode(),
                    o.getOrderDate() != null ? o.getOrderDate().format(DATE_FMT) : "-",
                    o.getCustomerName() + " (" + o.getCustomerCode() + ")",
                    o.getItems().size(),
                    PricingUtil.formatCurrency(o.getTotalCost()),
                    o.getStatus().getDisplayName(),
                    p != null ? p.getMethod().getDisplayName() : "-",
                    p != null ? p.getStatus().getDisplayName() : "-"
                });
            }
        });
    }

    private Order getSelected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= orders.size()) {
            UiTheme.showWarning(this, "Please select an order first.");
            return null;
        }
        return orders.get(row);
    }

    private void updateSelectedStatus() {
        Order o = getSelected();
        if (o == null) return;
        OrderStatus choice = (OrderStatus) JOptionPane.showInputDialog(
            this,
            "Select new status for order " + o.getCode() + ":",
            "Update Order Status",
            JOptionPane.PLAIN_MESSAGE,
            null,
            OrderStatus.values(),
            o.getStatus()
        );
        if (choice == null || choice == o.getStatus()) return;
        if (choice == OrderStatus.CANCELLED && !UiTheme.confirmAction(this, "Cancel Order",
            "Cancelling order " + o.getCode() + " will restore product stock. Continue?")) {
            return;
        }
        AsyncTask.run(this, () -> ServiceRegistry.get().orders().updateOrderStatus(o.getId(), choice), updated -> {
            UiTheme.showInfo(this, "Order " + updated.getCode() + " updated to " + updated.getStatus().getDisplayName() + ".");
            refresh();
            if (onDataChanged != null) onDataChanged.run();
        });
    }

    private void updateSelectedPayment() {
        Order o = getSelected();
        if (o == null) return;
        Payment p = o.getPayment();
        if (p == null) {
            UiTheme.showWarning(this, "No payment record exists for this order.");
            return;
        }
        PaymentStatus choice = (PaymentStatus) JOptionPane.showInputDialog(
            this,
            "Select payment status for " + p.getCode() + " (Order " + o.getCode() + "):",
            "Update Payment Status",
            JOptionPane.PLAIN_MESSAGE,
            null,
            PaymentStatus.values(),
            p.getStatus()
        );
        if (choice == null) return;
        String ref = JOptionPane.showInputDialog(this, "Payment reference code:", p.getReferenceCode());
        if (ref == null) return;

        AsyncTask.run(this, () -> {
            ServiceRegistry.get().orders().updatePaymentStatus(p.getId(), choice, ref.trim());
            return Boolean.TRUE;
        }, ok -> {
            UiTheme.showInfo(this, "Payment status updated.");
            refresh();
        });
    }

    private void viewReceipt() {
        Order o = getSelected();
        if (o == null) return;
        new ReceiptDialog(SwingUtilities.getWindowAncestor(this), o, ServiceRegistry.get().receipts())
            .setVisible(true);
    }

    private void deleteSelected() {
        Order o = getSelected();
        if (o == null) return;
        if (!UiTheme.confirmDelete(this, "Order " + o.getCode())) return;
        boolean restore = false;
        if (o.getStatus().holdsStock()) {
            restore = UiTheme.confirmAction(this, "Restore Stock",
                "Restore product stock for the deleted order?");
        }
        final boolean restoreStock = restore;
        AsyncTask.run(this, () -> {
            ServiceRegistry.get().orders().deleteOrder(o.getId(), restoreStock);
            return Boolean.TRUE;
        }, ok -> {
            UiTheme.showInfo(this, "Order deleted.");
            refresh();
            if (onDataChanged != null) onDataChanged.run();
        });
    }
}
