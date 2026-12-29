package com.shopping.ui.admin;

import com.shopping.model.Order;
import com.shopping.model.Product;
import com.shopping.service.ReportService;
import com.shopping.service.ServiceRegistry;
import com.shopping.ui.components.AsyncTask;
import com.shopping.ui.components.UiTheme;
import com.shopping.util.PricingUtil;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Admin overview dashboard with 6 live KPI cards, low-stock alerts, and recent orders.
 */
public class DashboardPanel extends JPanel {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final JPanel revenueCard = UiTheme.createKpiCard("Total Revenue (Non-Cancelled)", "ETB 0.00", UiTheme.SUCCESS);
    private final JPanel ordersCard = UiTheme.createKpiCard("Total Orders", "0", UiTheme.PRIMARY);
    private final JPanel pendingCard = UiTheme.createKpiCard("Pending Orders", "0", UiTheme.WARNING);
    private final JPanel customersCard = UiTheme.createKpiCard("Customers", "0", UiTheme.PRIMARY_LIGHT);
    private final JPanel productsCard = UiTheme.createKpiCard("Active Products", "0", UiTheme.PRIMARY);
    private final JPanel lowStockCard = UiTheme.createKpiCard("Low / Out of Stock", "0", UiTheme.DANGER);

    private final DefaultTableModel lowStockModel;
    private final DefaultTableModel recentOrdersModel;

    public DashboardPanel() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UiTheme.BG_CANVAS);
        UiTheme.setPadding(this, 14, 14, 14, 14);

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setBackground(UiTheme.BG_CANVAS);

        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setBackground(UiTheme.BG_CANVAS);
        JLabel title = new JLabel("Store Overview");
        title.setFont(UiTheme.FONT_HEADER);
        title.setForeground(UiTheme.PRIMARY);
        JButton refreshBtn = UiTheme.secondaryButton("Refresh Dashboard");
        refreshBtn.addActionListener(e -> refresh());
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnWrap.setBackground(UiTheme.BG_CANVAS);
        btnWrap.add(refreshBtn);
        headerRow.add(title, BorderLayout.WEST);
        headerRow.add(btnWrap, BorderLayout.EAST);

        JPanel kpiGrid = new JPanel(new GridLayout(2, 3, 12, 12));
        kpiGrid.setBackground(UiTheme.BG_CANVAS);
        kpiGrid.add(revenueCard);
        kpiGrid.add(ordersCard);
        kpiGrid.add(pendingCard);
        kpiGrid.add(customersCard);
        kpiGrid.add(productsCard);
        kpiGrid.add(lowStockCard);

        top.add(headerRow, BorderLayout.NORTH);
        top.add(kpiGrid, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        // Low-stock table
        lowStockModel = readOnlyModel(new String[]{"Code", "Product", "Category", "Stock", "Status"});
        JTable lowTable = new JTable(lowStockModel);
        UiTheme.styleTable(lowTable);
        UiTheme.alignCenter(lowTable, 0);
        UiTheme.alignCenter(lowTable, 3);
        UiTheme.applyBadgeRenderer(lowTable, 4);
        UiTheme.setPreferredColumnWidths(lowTable, 65, 180, 120, 60, 120);
        JPanel lowPane = wrapTable("Low / Out-of-Stock Alerts", lowTable);

        // Recent orders table
        recentOrdersModel = readOnlyModel(new String[]{"Order", "Date", "Customer", "Status", "Total"});
        JTable ordTable = new JTable(recentOrdersModel);
        UiTheme.styleTable(ordTable);
        UiTheme.alignCenter(ordTable, 0);
        UiTheme.applyBadgeRenderer(ordTable, 3);
        UiTheme.alignRight(ordTable, 4);
        UiTheme.setPreferredColumnWidths(ordTable, 70, 130, 150, 110, 120);
        JPanel ordPane = wrapTable("Recent Orders", ordTable);

        javax.swing.JTabbedPane split = new javax.swing.JTabbedPane();
        split.addTab("Stock Alerts", lowPane);
        split.addTab("Recent Orders", ordPane);
        add(split, BorderLayout.CENTER);

        JPanel charts = new JPanel(new GridLayout(1, 2, 12, 0));
        charts.setBackground(UiTheme.BG_CANVAS);
        charts.add(salesChart);
        charts.add(stockChart);
        split.insertTab("Charts", null, charts, null, 0);
        split.setSelectedIndex(0);
        com.shopping.ui.components.Cards.apply(lowTable, 1, -1);
        com.shopping.ui.components.Cards.apply(ordTable, 2, 4);
    }

    private final com.shopping.ui.components.BarChart salesChart = new com.shopping.ui.components.BarChart("Sales by Order Status (ETB)");
    private final com.shopping.ui.components.BarChart stockChart = new com.shopping.ui.components.BarChart("Lowest Stock Levels (units)");

    private DefaultTableModel readOnlyModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
    }

    private JPanel wrapTable(String heading, JTable table) {
        JPanel p = new JPanel(new BorderLayout(4, 6));
        p.setBackground(UiTheme.CARD_BG);
        p.setBorder(UiTheme.cardBorder(10));
        JLabel lbl = new JLabel(heading);
        lbl.setFont(UiTheme.FONT_SUBHEADER);
        lbl.setForeground(UiTheme.PRIMARY);
        p.add(lbl, BorderLayout.NORTH);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    public void refresh() {
        AsyncTask.run(this, () -> {
            ReportService reports = ServiceRegistry.get().reports();
            var summary = reports.getDashboardSummary();
            var lowStock = reports.getLowStockReport();
            var recent = reports.getOrdersReport();
            var all = ServiceRegistry.get().products().searchProducts(null, null, null, null, false,
                com.shopping.model.ProductSort.values()[0], false);
            return new Object[]{summary, lowStock, recent, all};
        }, data -> {
            var s = (ReportService.DashboardSummary) data[0];
            @SuppressWarnings("unchecked")
            List<Product> lowList = (List<Product>) data[1];
            @SuppressWarnings("unchecked")
            List<Order> ordList = (List<Order>) data[2];

            UiTheme.setKpiValue(revenueCard, PricingUtil.formatCurrency(s.totalRevenue()));
            UiTheme.setKpiValue(ordersCard, String.valueOf(s.totalOrders()));
            UiTheme.setKpiValue(pendingCard, String.valueOf(s.pendingOrders()));
            UiTheme.setKpiValue(customersCard, String.valueOf(s.totalCustomers()));
            UiTheme.setKpiValue(productsCard, String.valueOf(s.totalProducts()));
            UiTheme.setKpiValue(lowStockCard, s.lowStockCount() + " (" + s.outOfStockCount() + " out)");

            java.util.Map<String, Double> sales = new java.util.LinkedHashMap<>();
            for (Order o : ordList) {
                sales.merge(o.getStatus().getDisplayName(), o.getTotalCost().doubleValue(), Double::sum);
            }
            salesChart.setData(sales);

            @SuppressWarnings("unchecked")
            List<Product> all = (List<Product>) data[3];
            java.util.Map<String, Double> stock = new java.util.LinkedHashMap<>();
            all.stream().sorted(java.util.Comparator.comparingInt(Product::getStock)).limit(8)
                .forEach(p -> stock.put(p.getCode(), (double) p.getStock()));
            stockChart.setData(stock);

            lowStockModel.setRowCount(0);
            for (Product p : lowList) {
                lowStockModel.addRow(new Object[]{
                    p.getCode(), p.getName(), p.getCategoryName(), p.getStock(), p.getAvailabilityLabel()
                });
            }

            recentOrdersModel.setRowCount(0);
            int limit = Math.min(10, ordList.size());
            for (int i = 0; i < limit; i++) {
                Order o = ordList.get(i);
                recentOrdersModel.addRow(new Object[]{
                    o.getCode(),
                    o.getOrderDate() != null ? o.getOrderDate().format(DATE_FMT) : "-",
                    o.getCustomerName(),
                    o.getStatus().getDisplayName(),
                    PricingUtil.formatCurrency(o.getTotalCost())
                });
            }
        });
    }
}
