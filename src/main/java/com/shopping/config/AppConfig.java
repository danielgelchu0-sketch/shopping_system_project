package com.shopping.config;

import java.math.BigDecimal;

/**
 * Centralized application and business-rule constants.
 * Keeps pricing rules, currency formatting, and directory paths in one place.
 */
public final class AppConfig {

    public static final String APP_NAME = "Online Shopping System";
    public static final String APP_SUBTITLE = "Group 8 - Advanced Programming Project";
    public static final String APP_VERSION = "1.0.0";

    // Currency & pricing rules (Ethiopia defaults)
    public static final String CURRENCY = "ETB";
    public static final BigDecimal VAT_RATE = new BigDecimal("0.15");                  // 15% VAT
    public static final BigDecimal FLAT_DELIVERY_FEE = new BigDecimal("150.00");       // ETB 150 flat
    public static final BigDecimal FREE_DELIVERY_THRESHOLD = new BigDecimal("5000.00");// Free at/above ETB 5,000

    // Inventory alerts
    public static final int LOW_STOCK_THRESHOLD = 5;

    // Local product image storage folder (relative to project root)
    public static final String IMAGES_DIR = "images";
    public static final String EXPORTS_DIR = "exports";

    // Offline password recovery security questions
    public static final String[] SECURITY_QUESTIONS = {
        "What is the name of your university?",
        "What city were you born in?",
        "What is your favorite color?",
        "What was the name of your first school?",
        "What is your mother's maiden name?"
    };

    private AppConfig() {
        // Utility constants class
    }
}
