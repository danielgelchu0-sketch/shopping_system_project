package com.shopping.util;

import com.shopping.config.AppConfig;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

/**
 * Exact BigDecimal pricing calculations for line items, discounts, VAT, and delivery fees.
 */
public final class PricingUtil {

    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final BigDecimal ZERO = new BigDecimal("0.00");

    private static final DecimalFormat CURRENCY_FORMAT;

    static {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.US);
        CURRENCY_FORMAT = new DecimalFormat("#,##0.00", symbols);
    }

    private PricingUtil() {
    }

    /** Rounds a monetary amount to 2 decimal places using HALF_UP. */
    public static BigDecimal money(BigDecimal value) {
        if (value == null) {
            return ZERO;
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    /** Computes the gross amount before discount: unitPrice * quantity. */
    public static BigDecimal lineGross(BigDecimal unitPrice, int quantity) {
        return money(unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }

    /** Computes the discount amount for a single line item. */
    public static BigDecimal lineDiscount(BigDecimal unitPrice, BigDecimal discountPercent, int quantity) {
        if (discountPercent == null || discountPercent.compareTo(BigDecimal.ZERO) <= 0) {
            return ZERO;
        }
        BigDecimal gross = lineGross(unitPrice, quantity);
        return money(gross.multiply(discountPercent).divide(HUNDRED, 6, RoundingMode.HALF_UP));
    }

    /** Computes the net discounted line total: gross - discount. */
    public static BigDecimal lineTotal(BigDecimal unitPrice, BigDecimal discountPercent, int quantity) {
        return money(lineGross(unitPrice, quantity).subtract(lineDiscount(unitPrice, discountPercent, quantity)));
    }

    /** Computes the unit price after applying discount percent. */
    public static BigDecimal discountedUnitPrice(BigDecimal unitPrice, BigDecimal discountPercent) {
        if (discountPercent == null || discountPercent.compareTo(BigDecimal.ZERO) <= 0) {
            return money(unitPrice);
        }
        BigDecimal factor = BigDecimal.ONE.subtract(discountPercent.divide(HUNDRED, 6, RoundingMode.HALF_UP));
        return money(unitPrice.multiply(factor));
    }

    /**
     * Computes full order totals (subtotal, discount, 15% VAT, delivery fee, and grand total).
     */
    public static OrderTotals calculateOrderTotals(List<PricedLine> lines) {
        if (lines == null || lines.isEmpty()) {
            return new OrderTotals(ZERO, ZERO, ZERO, ZERO, ZERO, ZERO);
        }

        BigDecimal subtotal = ZERO;
        BigDecimal discountTotal = ZERO;

        for (PricedLine line : lines) {
            subtotal = subtotal.add(lineGross(line.unitPrice(), line.quantity()));
            discountTotal = discountTotal.add(lineDiscount(line.unitPrice(), line.discountPercent(), line.quantity()));
        }

        subtotal = money(subtotal);
        discountTotal = money(discountTotal);
        BigDecimal taxableAmount = money(subtotal.subtract(discountTotal));
        BigDecimal taxAmount = money(taxableAmount.multiply(AppConfig.VAT_RATE));
        BigDecimal deliveryFee = taxableAmount.compareTo(AppConfig.FREE_DELIVERY_THRESHOLD) >= 0
            ? ZERO
            : money(AppConfig.FLAT_DELIVERY_FEE);
        BigDecimal totalCost = money(taxableAmount.add(taxAmount).add(deliveryFee));

        return new OrderTotals(subtotal, discountTotal, taxableAmount, taxAmount, deliveryFee, totalCost);
    }

    /** Formats a BigDecimal as "ETB 1,250.00". */
    public static String formatCurrency(BigDecimal amount) {
        return AppConfig.CURRENCY + " " + CURRENCY_FORMAT.format(money(amount));
    }

    public record PricedLine(BigDecimal unitPrice, BigDecimal discountPercent, int quantity) {
    }

    public record OrderTotals(
        BigDecimal subtotal,
        BigDecimal discountTotal,
        BigDecimal taxableAmount,
        BigDecimal taxAmount,
        BigDecimal deliveryFee,
        BigDecimal totalCost
    ) {
    }
}
