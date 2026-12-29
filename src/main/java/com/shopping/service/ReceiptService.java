package com.shopping.service;

import com.shopping.config.AppConfig;
import com.shopping.model.Order;
import com.shopping.model.OrderItem;
import com.shopping.model.Payment;
import com.shopping.util.PricingUtil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;

/**
 * Generates printable HTML and plain-text order receipts and exports them to disk.
 */
public class ReceiptService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public String generateTextReceipt(Order order) {
        StringBuilder sb = new StringBuilder();
        String line = "========================================================";
        String thin = "--------------------------------------------------------";
        sb.append(line).append('\n');
        sb.append("           ").append(AppConfig.APP_NAME.toUpperCase()).append('\n');
        sb.append("           ").append(AppConfig.APP_SUBTITLE).append('\n');
        sb.append(line).append('\n');
        sb.append(String.format("Order ID      : %s%n", order.getCode()));
        sb.append(String.format("Order Date    : %s%n",
            order.getOrderDate() != null ? order.getOrderDate().format(DATE_FMT) : "-"));
        sb.append(String.format("Status        : %s%n", order.getStatus().getDisplayName()));
        sb.append(String.format("Customer      : %s (%s)%n", order.getCustomerName(), order.getCustomerCode()));
        sb.append(String.format("Email         : %s%n", order.getCustomerEmail()));
        sb.append(String.format("Ship To       : %s%n", order.getShippingAddress()));
        sb.append(thin).append('\n');
        sb.append(String.format("%-24s %4s %10s %13s%n", "Item", "Qty", "Disc", "Total"));
        sb.append(thin).append('\n');
        for (OrderItem item : order.getItems()) {
            String name = item.getProductNameSnapshot();
            if (name.length() > 23) name = name.substring(0, 21) + "..";
            sb.append(String.format("%-24s %4d %9.1f%% %13s%n",
                name, item.getQuantity(), item.getDiscountSnapshot(),
                PricingUtil.formatCurrency(item.getLineTotal())));
        }
        sb.append(thin).append('\n');
        sb.append(String.format("%-38s %16s%n", "Subtotal:", PricingUtil.formatCurrency(order.getSubtotal())));
        sb.append(String.format("%-38s %16s%n", "Discounts:", "-" + PricingUtil.formatCurrency(order.getDiscountTotal())));
        sb.append(String.format("%-38s %16s%n", "VAT (15%):", PricingUtil.formatCurrency(order.getTaxAmount())));
        sb.append(String.format("%-38s %16s%n", "Delivery Fee:", PricingUtil.formatCurrency(order.getDeliveryFee())));
        sb.append(line).append('\n');
        sb.append(String.format("%-38s %16s%n", "GRAND TOTAL:", PricingUtil.formatCurrency(order.getTotalCost())));
        sb.append(line).append('\n');

        Payment payment = order.getPayment();
        if (payment != null) {
            sb.append(String.format("Payment Code  : %s%n", payment.getCode()));
            sb.append(String.format("Method        : %s%n", payment.getMethod().getDisplayName()));
            sb.append(String.format("Payment Stat. : %s%n", payment.getStatus().getDisplayName()));
            sb.append(String.format("Reference     : %s%n",
                payment.getReferenceCode() != null ? payment.getReferenceCode() : "-"));
            sb.append(thin).append('\n');
        }
        sb.append("         Thank you for shopping with us!\n");
        return sb.toString();
    }

    public String generateHtmlReceipt(Order order) {
        StringBuilder rows = new StringBuilder();
        for (OrderItem item : order.getItems()) {
            rows.append("<tr>")
                .append("<td>").append(escape(item.getProductNameSnapshot())).append("</td>")
                .append("<td style='text-align:center'>").append(item.getQuantity()).append("</td>")
                .append("<td style='text-align:right'>").append(PricingUtil.formatCurrency(item.getUnitPriceSnapshot())).append("</td>")
                .append("<td style='text-align:right'>").append(item.getDiscountSnapshot()).append("%</td>")
                .append("<td style='text-align:right'><b>").append(PricingUtil.formatCurrency(item.getLineTotal())).append("</b></td>")
                .append("</tr>");
        }

        Payment p = order.getPayment();
        String paymentHtml = p == null ? "" :
            "<div style='margin-top:12px;padding:10px;background:#f4f6f9;border:1px solid #d7dee8;'>"
                + "<b>Payment Details</b><br>"
                + "Code: " + escape(p.getCode()) + " &nbsp;|&nbsp; "
                + "Method: " + escape(p.getMethod().getDisplayName()) + " &nbsp;|&nbsp; "
                + "Status: <b>" + escape(p.getStatus().getDisplayName()) + "</b><br>"
                + "Reference: " + escape(p.getReferenceCode() != null ? p.getReferenceCode() : "-")
                + "</div>";

        return "<html><body style='font-family:Sans-Serif;font-size:12px;color:#1f2937;padding:14px;'>"
            + "<h2 style='margin:0;color:#1e3a5f;'>" + escape(AppConfig.APP_NAME) + "</h2>"
            + "<div style='color:#6b7280;margin-bottom:10px;'>" + escape(AppConfig.APP_SUBTITLE) + " &mdash; Official Order Receipt</div>"
            + "<hr style='border:0;border-top:2px solid #1e3a5f;'>"
            + "<table style='width:100%;margin-bottom:10px;'>"
            + "<tr><td><b>Order:</b> " + escape(order.getCode()) + "</td>"
            + "<td style='text-align:right'><b>Date:</b> " + (order.getOrderDate() != null ? order.getOrderDate().format(DATE_FMT) : "-") + "</td></tr>"
            + "<tr><td><b>Customer:</b> " + escape(order.getCustomerName()) + " (" + escape(order.getCustomerCode()) + ")</td>"
            + "<td style='text-align:right'><b>Status:</b> " + escape(order.getStatus().getDisplayName()) + "</td></tr>"
            + "<tr><td colspan='2'><b>Ship To:</b> " + escape(order.getShippingAddress()) + "</td></tr>"
            + "</table>"
            + "<table style='width:100%;border-collapse:collapse;' border='1' cellpadding='5' cellspacing='0'>"
            + "<tr style='background:#1e3a5f;color:white;'>"
            + "<th align='left'>Product</th><th>Qty</th><th align='right'>Unit Price</th><th align='right'>Disc</th><th align='right'>Line Total</th></tr>"
            + rows
            + "</table>"
            + "<table style='width:100%;margin-top:10px;'>"
            + "<tr><td align='right'>Subtotal:</td><td align='right' width='140'>" + PricingUtil.formatCurrency(order.getSubtotal()) + "</td></tr>"
            + "<tr><td align='right'>Discounts:</td><td align='right'>-" + PricingUtil.formatCurrency(order.getDiscountTotal()) + "</td></tr>"
            + "<tr><td align='right'>VAT (15%):</td><td align='right'>" + PricingUtil.formatCurrency(order.getTaxAmount()) + "</td></tr>"
            + "<tr><td align='right'>Delivery Fee:</td><td align='right'>" + PricingUtil.formatCurrency(order.getDeliveryFee()) + "</td></tr>"
            + "<tr><td align='right' style='font-size:14px;color:#1e3a5f;'><b>Grand Total:</b></td>"
            + "<td align='right' style='font-size:14px;color:#1e3a5f;'><b>" + PricingUtil.formatCurrency(order.getTotalCost()) + "</b></td></tr>"
            + "</table>"
            + paymentHtml
            + "<p style='text-align:center;color:#6b7280;margin-top:16px;'>Thank you for shopping with us!</p>"
            + "</body></html>";
    }

    public Path exportReceipt(Order order, Path targetFile) throws IOException {
        if (targetFile.getParent() != null) {
            Files.createDirectories(targetFile.getParent());
        }
        String name = targetFile.getFileName().toString().toLowerCase();
        String content = name.endsWith(".html") || name.endsWith(".htm")
            ? generateHtmlReceipt(order)
            : generateTextReceipt(order);
        Files.writeString(targetFile, content, StandardCharsets.UTF_8);
        return targetFile;
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;");
    }
}
