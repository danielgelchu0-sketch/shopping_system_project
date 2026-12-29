package com.shopping.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PricingUtilTest {

    @Test
    void emptyCartTotalsAreZero() {
        PricingUtil.OrderTotals totals = PricingUtil.calculateOrderTotals(List.of());
        assertEquals(new BigDecimal("0.00"), totals.subtotal());
        assertEquals(new BigDecimal("0.00"), totals.discountTotal());
        assertEquals(new BigDecimal("0.00"), totals.taxAmount());
        assertEquals(new BigDecimal("0.00"), totals.deliveryFee());
        assertEquals(new BigDecimal("0.00"), totals.totalCost());
    }

    @Test
    void calculatesDiscountVatAndDeliveryBelowThreshold() {
        // 2 * 1000 = 2000 gross, 10% discount = 200, taxable = 1800
        // VAT 15% = 270, delivery = 150 (< 5000), total = 2220
        var totals = PricingUtil.calculateOrderTotals(List.of(
            new PricingUtil.PricedLine(new BigDecimal("1000.00"), new BigDecimal("10.00"), 2)
        ));
        assertEquals(new BigDecimal("2000.00"), totals.subtotal());
        assertEquals(new BigDecimal("200.00"), totals.discountTotal());
        assertEquals(new BigDecimal("1800.00"), totals.taxableAmount());
        assertEquals(new BigDecimal("270.00"), totals.taxAmount());
        assertEquals(new BigDecimal("150.00"), totals.deliveryFee());
        assertEquals(new BigDecimal("2220.00"), totals.totalCost());
    }

    @Test
    void waivesDeliveryFeeAtOrAboveThreshold() {
        // 1 * 6000 = 6000 gross, 0% discount, taxable = 6000 (>= 5000 -> free delivery)
        // VAT 15% = 900, delivery = 0, total = 6900
        var totals = PricingUtil.calculateOrderTotals(List.of(
            new PricingUtil.PricedLine(new BigDecimal("6000.00"), BigDecimal.ZERO, 1)
        ));
        assertEquals(new BigDecimal("6000.00"), totals.taxableAmount());
        assertEquals(new BigDecimal("900.00"), totals.taxAmount());
        assertEquals(new BigDecimal("0.00"), totals.deliveryFee());
        assertEquals(new BigDecimal("6900.00"), totals.totalCost());
    }

    @Test
    void formatsCurrencyInEtb() {
        assertEquals("ETB 1,250.50", PricingUtil.formatCurrency(new BigDecimal("1250.5")));
    }
}
