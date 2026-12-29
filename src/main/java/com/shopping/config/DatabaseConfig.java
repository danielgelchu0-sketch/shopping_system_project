package com.shopping.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Loads JDBC settings for WampServer/MySQL and provides database connections.
 *
 * <p>Configuration precedence (highest wins):</p>
 * <ol>
 *   <li>Environment variables (SHOP_DB_HOST, SHOP_DB_PORT, SHOP_DB_NAME, SHOP_DB_USER, SHOP_DB_PASSWORD)</li>
 *   <li>Local override file: src/main/resources/db.local.properties (classpath or working directory)</li>
 *   <li>Default tracked file: src/main/resources/db.properties</li>
 * </ol>
 */
public final class DatabaseConfig {

    private static final String DEFAULT_PROPS = "/db.properties";
    private static final String LOCAL_PROPS = "/db.local.properties";
    private static final Path LOCAL_FILE_PATH = Path.of("src", "main", "resources", "db.local.properties");

    private static final Properties PROPS = loadProperties();

    private DatabaseConfig() {
    }

    private static Properties loadProperties() {
        Properties props = new Properties();

        // 1. Tracked defaults
        try (InputStream in = DatabaseConfig.class.getResourceAsStream(DEFAULT_PROPS)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("[WARN] Failed to load " + DEFAULT_PROPS + ": " + e.getMessage());
        }

        // 2. Local override on classpath
        try (InputStream in = DatabaseConfig.class.getResourceAsStream(LOCAL_PROPS)) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            System.err.println("[WARN] Failed to load " + LOCAL_PROPS + ": " + e.getMessage());
        }

        // 3. Local override on disk (if running without copying into target/classes yet)
        if (Files.isRegularFile(LOCAL_FILE_PATH)) {
            try (InputStream in = Files.newInputStream(LOCAL_FILE_PATH)) {
                props.load(in);
            } catch (IOException e) {
                System.err.println("[WARN] Failed to load " + LOCAL_FILE_PATH + ": " + e.getMessage());
            }
        }

        return props;
    }

    private static String resolve(String envKey, String propKey, String fallback) {
        String env = System.getenv(envKey);
        if (env != null && !env.isEmpty()) {
            return env;
        }
        String val = PROPS.getProperty(propKey);
        return val != null ? val.trim() : fallback;
    }

    public static String getHost() {
        return resolve("SHOP_DB_HOST", "db.host", "localhost");
    }

    public static String getPort() {
        return resolve("SHOP_DB_PORT", "db.port", "3306");
    }

    public static String getDatabaseName() {
        return resolve("SHOP_DB_NAME", "db.name", "online_shopping_db");
    }

    public static String getUser() {
        return resolve("SHOP_DB_USER", "db.user", "root");
    }

    public static String getPassword() {
        String env = System.getenv("SHOP_DB_PASSWORD");
        if (env != null) {
            return env;
        }
        return PROPS.getProperty("db.password", "");
    }

    public static String getJdbcUrl() {
        String params = PROPS.getProperty(
            "db.params",
            "useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Africa/Addis_Ababa"
        ).trim();
        String base = "jdbc:mysql://" + getHost() + ":" + getPort() + "/" + getDatabaseName();
        return params.isEmpty() ? base : base + "?" + params;
    }

    /**
     * Opens a new JDBC connection. Always use inside a try-with-resources block.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getJdbcUrl(), getUser(), getPassword());
    }

    /**
     * Verifies database connectivity and returns a friendly status result.
     */
    public static ConnectionStatus testConnection() {
        try (Connection conn = getConnection()) {
            String product = conn.getMetaData().getDatabaseProductName();
            String version = conn.getMetaData().getDatabaseProductVersion();
            return new ConnectionStatus(true, "Connected to " + product + " " + version + " (" + getDatabaseName() + ")");
        } catch (SQLException e) {
            String hint = "Make sure WampServer is running (green icon), "
                + "database '" + getDatabaseName() + "' is imported via phpMyAdmin, "
                + "and port " + getPort() + " matches your MySQL port (3306 or 3307).";
            return new ConnectionStatus(false, e.getMessage() + "\n\n" + hint);
        }
    }

    public record ConnectionStatus(boolean ok, String message) {
    }
}
