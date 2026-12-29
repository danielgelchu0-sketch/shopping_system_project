package com.shopping.service;

import com.shopping.model.Admin;
import com.shopping.model.Customer;
import com.shopping.model.Order;
import com.shopping.model.OrderItem;
import com.shopping.model.OrderStatus;
import com.shopping.model.Payment;
import com.shopping.model.PaymentMethod;
import com.shopping.model.PaymentStatus;
import com.shopping.util.SessionContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServiceLayerTest {

    @AfterEach
    void cleanupSession() {
        SessionContext.logout();
    }

    @Test
    void sessionContextEnforcesRbac() {
        assertFalse(SessionContext.isLoggedIn());
        assertThrows(ServiceException.class, SessionContext::requireUser);
        assertThrows(ServiceException.class, SessionContext::requireAdmin);

        Customer customer = new Customer(1, "C001", "John", "j@x.com", "0912345678",
            "Addis", "h", "Q", "A", true);
        SessionContext.login(customer);
        assertTrue(SessionContext.isLoggedIn());
        assertFalse(SessionContext.isAdmin());
        assertThrows(ServiceException.class, SessionContext::requireAdmin);

        Admin admin = new Admin(2, "A001", "Admin", "a@x.com", "0911000001",
            "Haramaya", "h", "Q", "A", true);
        SessionContext.login(admin);
        assertTrue(SessionContext.isAdmin());
        assertEquals(admin, SessionContext.requireAdmin());
    }

    @Test
    void receiptServiceGeneratesTextHtmlAndExports(@TempDir Path tempDir) throws Exception {
        Order order = new Order(1, "O001", 2, "C001", "John Doe", "john@example.com",
            new BigDecimal("67400.00"), new BigDecimal("6500.00"),
            new BigDecimal("9135.00"), BigDecimal.ZERO, new BigDecimal("70035.00"),
            OrderStatus.DELIVERED, "Bole, Addis Ababa", LocalDateTime.of(2026, 12, 10, 10, 30));
        order.setItems(List.of(
            new OrderItem(1, 1, 1, "P001", "Laptop Pro 15",
                new BigDecimal("65000.00"), new BigDecimal("10.00"), 1, new BigDecimal("58500.00"))
        ));
        order.setPayment(new Payment(1, "PAY001", 1, "O001", 2, "John Doe",
            new BigDecimal("70035.00"), PaymentMethod.TELEBIRR, PaymentStatus.PAID,
            "TB-2026-0001", LocalDateTime.of(2026, 12, 10, 10, 32),
            LocalDateTime.of(2026, 12, 10, 10, 30)));

        ReceiptService svc = new ReceiptService();
        String text = svc.generateTextReceipt(order);
        assertTrue(text.contains("O001"));
        assertTrue(text.contains("Laptop Pro 15"));
        assertTrue(text.contains("ETB 70,035.00"));
        assertTrue(text.contains("TB-2026-0001"));

        String html = svc.generateHtmlReceipt(order);
        assertTrue(html.contains("<html>"));
        assertTrue(html.contains("Official Order Receipt"));
        assertTrue(html.contains("Telebirr / Mobile Money"));

        Path outHtml = tempDir.resolve("receipt_O001.html");
        svc.exportReceipt(order, outHtml);
        assertTrue(Files.exists(outHtml));
        assertTrue(Files.readString(outHtml).contains("O001"));

        Path outTxt = tempDir.resolve("receipt_O001.txt");
        svc.exportReceipt(order, outTxt);
        assertTrue(Files.readString(outTxt).contains("GRAND TOTAL:"));
    }

    @Test
    void reportServiceExportsEscapedCsv(@TempDir Path tempDir) throws Exception {
        ReportService svc = new ReportService(null, null, null);
        Path csv = tempDir.resolve("report.csv");
        svc.exportCsv(
            csv,
            List.of("Product", "Price"),
            List.of(List.of("Laptop \"Pro\", 15\"", "ETB 65,000.00"))
        );
        String content = Files.readString(csv);
        assertTrue(content.contains("\"Product\",\"Price\""));
        assertTrue(content.contains("\"Laptop \"\"Pro\"\", 15\"\"\",\"ETB 65,000.00\""));
    }
}
