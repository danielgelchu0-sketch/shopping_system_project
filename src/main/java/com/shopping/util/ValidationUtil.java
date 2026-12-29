package com.shopping.util;

import java.math.BigDecimal;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Centralized input validation rules shared by services and Swing forms.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    // Accepts Ethiopian (e.g. 0912345678, +251912345678) and general international numbers
    private static final Pattern PHONE_PATTERN =
        Pattern.compile("^\\+?[0-9\\-\\s]{9,18}$");

    private static final Set<String> ALLOWED_IMAGE_EXTS =
        Set.of("png", "jpg", "jpeg", "gif");

    private ValidationUtil() {
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        if (phone == null) {
            return false;
        }
        String trimmed = phone.trim();
        if (!PHONE_PATTERN.matcher(trimmed).matches()) {
            return false;
        }
        String digitsOnly = trimmed.replaceAll("[^0-9]", "");
        return digitsOnly.length() >= 9 && digitsOnly.length() <= 15;
    }

    /**
     * Requires at least 6 characters with at least one letter and one digit.
     */
    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isLetter(c)) hasLetter = true;
            if (Character.isDigit(c)) hasDigit = true;
        }
        return hasLetter && hasDigit;
    }

    public static boolean isValidPrice(BigDecimal price) {
        return price != null && price.compareTo(BigDecimal.ZERO) > 0;
    }

    public static boolean isValidDiscount(BigDecimal discountPercent) {
        return discountPercent != null
            && discountPercent.compareTo(BigDecimal.ZERO) >= 0
            && discountPercent.compareTo(new BigDecimal("100")) <= 0;
    }

    public static boolean isValidStock(int stock) {
        return stock >= 0;
    }

    public static boolean isValidQuantity(int qty) {
        return qty > 0;
    }

    public static boolean isSupportedImageFilename(String filename) {
        if (filename == null || !filename.contains(".")) {
            return false;
        }
        String ext = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
        return ALLOWED_IMAGE_EXTS.contains(ext);
    }
}
