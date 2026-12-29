package com.shopping.util;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    @Test
    void validatesEmails() {
        assertTrue(ValidationUtil.isValidEmail("john@example.com"));
        assertTrue(ValidationUtil.isValidEmail("admin@shop.et"));
        assertFalse(ValidationUtil.isValidEmail("invalid-email"));
        assertFalse(ValidationUtil.isValidEmail("a@b"));
        assertFalse(ValidationUtil.isValidEmail(""));
    }

    @Test
    void validatesPhones() {
        assertTrue(ValidationUtil.isValidPhone("0912345678"));
        assertTrue(ValidationUtil.isValidPhone("+251 912 345 678"));
        assertFalse(ValidationUtil.isValidPhone("12345"));
        assertFalse(ValidationUtil.isValidPhone("abc9123456"));
    }

    @Test
    void validatesPasswordStrength() {
        assertTrue(ValidationUtil.isStrongPassword("Pass@123"));
        assertTrue(ValidationUtil.isStrongPassword("abc123"));
        assertFalse(ValidationUtil.isStrongPassword("abcde"));
        assertFalse(ValidationUtil.isStrongPassword("abcdef"));
        assertFalse(ValidationUtil.isStrongPassword("123456"));
    }

    @Test
    void validatesNumericRulesAndImages() {
        assertTrue(ValidationUtil.isValidPrice(new BigDecimal("0.01")));
        assertFalse(ValidationUtil.isValidPrice(BigDecimal.ZERO));
        assertTrue(ValidationUtil.isValidDiscount(BigDecimal.ZERO));
        assertTrue(ValidationUtil.isValidDiscount(new BigDecimal("100")));
        assertFalse(ValidationUtil.isValidDiscount(new BigDecimal("100.01")));
        assertTrue(ValidationUtil.isValidStock(0));
        assertFalse(ValidationUtil.isValidStock(-1));
        assertTrue(ValidationUtil.isValidQuantity(1));
        assertFalse(ValidationUtil.isValidQuantity(0));
        assertTrue(ValidationUtil.isSupportedImageFilename("laptop.PNG"));
        assertTrue(ValidationUtil.isSupportedImageFilename("shoe.jpg"));
        assertFalse(ValidationUtil.isSupportedImageFilename("malware.exe"));
        assertFalse(ValidationUtil.isSupportedImageFilename("noext"));
    }
}
