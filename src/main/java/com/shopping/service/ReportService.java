package com.shopping.service;

import com.shopping.config.AppConfig;
import com.shopping.dao.OrderDao;
import com.shopping.dao.ProductDao;
import com.shopping.dao.UserDao;
import com.shopping.model.Order;
import com.shopping.model.OrderItem;
import com.shopping.model.OrderStatus;
import com.shopping.model.Product;
import com.shopping.model.Role;
import com.shopping.util.PricingUtil;
import com.shopping.util.SessionContext;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Generates admin KPI summaries, inventory/sales/revenue reports, and CSV exports.
 */
public class ReportService {

    private final ProductDao productDao;
    private final OrderDao orderDao;
    private final UserDao userDao;

    public ReportService(ProductDao productDao, OrderDao orderDao, UserDao userDao) {
        this.productDao = productDao;
        this.orderDao = orderDao;
        this.userDao = userDao;
    }

    public DashboardSummary getDashboardSummary() {
        SessionContext.requireAdmin();
        int totalProducts = productDao.countAll(false);
        int outOfStock = productDao.countOutOfStock();
        int lowStock = productDao.findLowStock(AppConfig.LOW_STOCK_THRESHOLD).size();
        int totalCustomers = userDao.countByRole(Role.CUSTOMER);
        int totalOrders = orderDao.countAll();
        int pendingOrders = orderDao.countByStatus(OrderStatus.PENDING);
        BigDecimal totalRevenue = PricingUtil.money(orderDao.sumRevenue());
        return new DashboardSummary(
            totalProducts, outOfStock, lowStock, totalCustomers,
            totalOrders, pendingOrders, totalRevenue
        );
    }

    public List<Product> getLowStockReport() {
        SessionContext.requireAdmin();
        return productDao.findLowStock(AppConfig.LOW_STOCK_THRESHOLD);
    }

    public List<Product> getInventoryReport() {
        SessionContext.requireAdmin();
        return productDao.findAll(true);
    }

    public List<Order> getOrdersReport() {
        SessionContext.requireAdmin();
        return orderDao.findAll();
    }

    public List<SalesByStatusRow> getSalesByStatus() {
        SessionContext.requireAdmin();
        List<Order> orders = orderDao.findAll();
        Map<OrderStatus, SalesByStatusRow> map = new LinkedHashMap<>();
        for (OrderStatus status : OrderStatus.values()) {
            map.put(status, new SalesByStatusRow(status, 0, BigDecimal.ZERO));
        }
        for (Order o : orders) {
            SalesByStatusRow prev = map.get(o.getStatus());
            map.put(o.getStatus(), new SalesByStatusRow(
                o.getStatus(),
                prev.orderCount() + 1,
                PricingUtil.money(prev.totalAmount().add(o.getTotalCost()))
            ));
        }
        return map.values().stream().toList();
    }

    public List<ProductSalesRow> getTopSellingProducts() {
        SessionContext.requireAdmin();
        List<Order> orders = orderDao.findAll();
        Map<Integer, ProductSalesRow> map = new LinkedHashMap<>();
        for (Order o : orders) {
            if (o.getStatus() == OrderStatus.CANCELLED) continue;
            for (OrderItem item : o.getItems()) {
                ProductSalesRow prev = map.get(item.getProductId());
                if (prev == null) {
                    map.put(item.getProductId(), new ProductSalesRow(
                        item.getProductCode(),
                        item.getProductNameSnapshot(),
                        item.getQuantity(),
                        PricingUtil.money(item.getLineTotal())
                    ));
                } else {
                    map.put(item.getProductId(), new ProductSalesRow(
                        prev.productCode(),
                        prev.productName(),
                        prev.unitsSold() + item.getQuantity(),
                        PricingUtil.money(prev.salesAmount().add(item.getLineTotal()))
                    ));
                }
            }
        }
        return map.values().stream()
            .sorted(Comparator.comparing(ProductSalesRow::salesAmount).reversed())
            .toList();
    }

    public void exportCsv(Path targetFile, List<String> headers, List<List<String>> rows) throws IOException {
        if (targetFile.getParent() != null) {
            Files.createDirectories(targetFile.getParent());
        }
        StringBuilder sb = new StringBuilder();
        sb.append(toCsvLine(headers)).append('\n');
        for (List<String> row : rows) {
            sb.append(toCsvLine(row)).append('\n');
        }
        Files.writeString(targetFile, sb.toString(), StandardCharsets.UTF_8);
    }

    private String toCsvLine(List<String> cells) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) sb.append(',');
            String cell = cells.get(i) != null ? cells.get(i) : "";
            String escaped = cell.replace("\"", "\"\"");
            sb.append('"').append(escaped).append('"');
        }
        return sb.toString();
    }

    public record DashboardSummary(
        int totalProducts,
        int outOfStockCount,
        int lowStockCount,
        int totalCustomers,
        int totalOrders,
        int pendingOrders,
        BigDecimal totalRevenue
    ) {
    }

    public record SalesByStatusRow(OrderStatus status, int orderCount, BigDecimal totalAmount) {
    }

    public record ProductSalesRow(String productCode, String productName, int unitsSold, BigDecimal salesAmount) {
    }
}
