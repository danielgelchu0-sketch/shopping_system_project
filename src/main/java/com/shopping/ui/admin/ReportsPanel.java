package com.shopping.ui.admin;

import com.shopping.config.AppConfig;
import com.shopping.model.Order;
import com.shopping.model.Product;
import com.shopping.service.ReportService;
import com.shopping.service.ServiceRegistry;
import com.shopping.ui.components.AsyncTask;
import com.shopping.ui.components.UiTheme;
import com.shopping.ui.components.WrapLayout;
import com.shopping.util.PricingUtil;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Admin Reports & CSV Export panel covering products, stock, low stock, orders, sales, and revenue.
 */
public class ReportsPanel extends JPanel {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final JComboBox<String> reportTypeBox = new JComboBox<>(new String[]{
        "Sales & Revenue by Order Status",
        "Top Selling Products",
        "Full Product & Stock Inventory",
        "Low / Out-of-Stock Products",
        "All Customer Orders"
    });
    private final DefaultTableModel tableModel = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int col) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JLabel summaryLabel = new JLabel("Total Revenue: -");

    private List<String> currentHeaders = List.of();
    private List<List<String>> currentRows = List.of();

    public ReportsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.BG_CANVAS);
        UiTheme.setPadding(this, 12, 12, 12, 12);

        JPanel toolbar = new JPanel(new WrapLayout(FlowLayout.LEFT, 10, 6));
        toolbar.setBackground(UiTheme.CARD_BG);
        toolbar.setBorder(UiTheme.cardBorder(4));

        toolbar.add(new JLabel("Report:"));
        toolbar.add(reportTypeBox);

        JButton generateBtn = UiTheme.primaryButton("Generate Report");
        JLabel stamp = new JLabel();
        generateBtn.addActionListener(e -> {
            refresh();
            stamp.setText("Refreshed at " + java.time.LocalTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
        });
        JButton exportBtn = UiTheme.successButton("Export CSV");
        exportBtn.addActionListener(e -> exportCsv());

        toolbar.add(generateBtn);
        toolbar.add(exportBtn);
        toolbar.add(stamp);
        JLabel heading = new JLabel("<html><b style='font-size:14px'>Reports &amp; Export</b><br>"
            + "Choose a report, generate it, then export it as CSV.</html>");
        heading.setOpaque(true);
        heading.setBackground(UiTheme.CARD_BG);
        heading.setBorder(UiTheme.cardBorder(10));
        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setBackground(UiTheme.BG_CANVAS);
        north.add(heading, BorderLayout.NORTH);
        north.add(toolbar, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        UiTheme.styleTable(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        footer.setBackground(UiTheme.CARD_BG);
        footer.setBorder(UiTheme.cardBorder(6));
        summaryLabel.setFont(UiTheme.FONT_HEADER);
        summaryLabel.setForeground(UiTheme.PRIMARY);
        footer.add(summaryLabel);
        add(footer, BorderLayout.SOUTH);

        reportTypeBox.addActionListener(e -> refresh());
    }

    public void refresh() {
        int idx = reportTypeBox.getSelectedIndex();
        AsyncTask.run(this, () -> buildReport(idx), result -> {
            currentHeaders = result.headers();
            currentRows = result.rows();
            tableModel.setDataVector(
                toMatrix(currentRows),
                currentHeaders.toArray(new String[0])
            );
            summaryLabel.setText(result.summary());
        });
    }

    private ReportData buildReport(int index) {
        ReportService svc = ServiceRegistry.get().reports();
        var dash = svc.getDashboardSummary();
        String revText = "Total Revenue: " + PricingUtil.formatCurrency(dash.totalRevenue());

        return switch (index) {
            case 0 -> {
                List<String> headers = List.of("Order Status", "Order Count", "Total Amount");
                List<List<String>> rows = svc.getSalesByStatus().stream()
                    .map(r -> List.of(r.status().getDisplayName(), String.valueOf(r.orderCount()),
                        PricingUtil.formatCurrency(r.totalAmount())))
                    .toList();
                yield new ReportData(headers, rows, revText + "  |  Total Orders: " + dash.totalOrders());
            }
            case 1 -> {
                List<String> headers = List.of("Product Code", "Product Name", "Units Sold", "Sales Amount");
                List<List<String>> rows = svc.getTopSellingProducts().stream()
                    .map(r -> List.of(r.productCode(), r.productName(), String.valueOf(r.unitsSold()),
                        PricingUtil.formatCurrency(r.salesAmount())))
                    .toList();
                yield new ReportData(headers, rows, revText);
            }
            case 2 -> {
                List<String> headers = List.of("Code", "Name", "Category", "Price", "Discount %", "Stock", "Active");
                List<List<String>> rows = new ArrayList<>();
                for (Product p : svc.getInventoryReport()) {
                    rows.add(List.of(p.getCode(), p.getName(), p.getCategoryName(),
                        PricingUtil.formatCurrency(p.getPrice()), p.getDiscountPercent().toPlainString(),
                        String.valueOf(p.getStock()), p.isActive() ? "Yes" : "No"));
                }
                yield new ReportData(headers, rows, "Total Active Products: " + dash.totalProducts()
                    + "  |  Out of Stock: " + dash.outOfStockCount());
            }
            case 3 -> {
                List<String> headers = List.of("Code", "Name", "Category", "Stock", "Status");
                List<List<String>> rows = svc.getLowStockReport().stream()
                    .map(p -> List.of(p.getCode(), p.getName(), p.getCategoryName(),
                        String.valueOf(p.getStock()), p.getAvailabilityLabel()))
                    .toList();
                yield new ReportData(headers, rows, "Low/Out-of-Stock Items: " + rows.size());
            }
            default -> {
                List<String> headers = List.of("Order Code", "Date", "Customer", "Status", "Subtotal", "Discount", "VAT", "Delivery", "Total");
                List<List<String>> rows = new ArrayList<>();
                for (Order o : svc.getOrdersReport()) {
                    rows.add(Arrays.asList(
                        o.getCode(),
                        o.getOrderDate() != null ? o.getOrderDate().format(DATE_FMT) : "-",
                        o.getCustomerName(),
                        o.getStatus().getDisplayName(),
                        PricingUtil.formatCurrency(o.getSubtotal()),
                        PricingUtil.formatCurrency(o.getDiscountTotal()),
                        PricingUtil.formatCurrency(o.getTaxAmount()),
                        PricingUtil.formatCurrency(o.getDeliveryFee()),
                        PricingUtil.formatCurrency(o.getTotalCost())
                    ));
                }
                yield new ReportData(headers, rows, revText + "  |  Orders: " + rows.size());
            }
        };
    }

    private Object[][] toMatrix(List<List<String>> rows) {
        Object[][] data = new Object[rows.size()][];
        for (int i = 0; i < rows.size(); i++) {
            data[i] = rows.get(i).toArray(new Object[0]);
        }
        return data;
    }

    private void exportCsv() {
        if (currentHeaders.isEmpty()) {
            UiTheme.showWarning(this, "Generate a report first before exporting.");
            return;
        }
        JFileChooser chooser = new JFileChooser(new File(AppConfig.EXPORTS_DIR));
        chooser.setSelectedFile(new File("shopping_report.csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("CSV File (*.csv)", "csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            Path target = chooser.getSelectedFile().toPath();
            AsyncTask.run(this, () -> {
                ServiceRegistry.get().reports().exportCsv(target, currentHeaders, currentRows);
                return target;
            }, saved -> UiTheme.showInfo(this, "Report exported to:\n" + saved.toAbsolutePath()));
        }
    }

    private record ReportData(List<String> headers, List<List<String>> rows, String summary) {
    }
}
