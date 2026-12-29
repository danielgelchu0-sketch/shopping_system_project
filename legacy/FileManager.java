// ============================================================
// FileManager.java
// Handles all CSV file reading and writing.
// Implements requirement #2: permanent storage with CSV files.
// ============================================================

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    // ---- File paths ----
    private static final String DATA_DIR      = "data/";
    public  static final String CUSTOMERS_CSV = DATA_DIR + "customers.csv";
    public  static final String PRODUCTS_CSV  = DATA_DIR + "products.csv";
    public  static final String ORDERS_CSV    = DATA_DIR + "orders.csv";

    // ---- Ensure data directory exists ----
    public static void init() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) dir.mkdirs();
    }

    // ---- Read all lines from a file ----
    public static List<String> readLines(String filePath) {
        List<String> lines = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) return lines;   // return empty list if file not yet created

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) lines.add(line);
            }
        } catch (IOException e) {
            System.out.println("[ERROR] Could not read file: " + filePath + " — " + e.getMessage());
        }
        return lines;
    }

    // ---- Write all lines to a file (overwrites completely) ----
    public static void writeLines(String filePath, List<String> lines) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath, false))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("[ERROR] Could not write file: " + filePath + " — " + e.getMessage());
        }
    }

    // ---- Append a single line ----
    public static void appendLine(String filePath, String line) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath, true))) {
            bw.write(line);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("[ERROR] Could not append to file: " + filePath + " — " + e.getMessage());
        }
    }

    // ---- Load all Customers ----
    public static List<Customer> loadCustomers() {
        List<Customer> list = new ArrayList<>();
        for (String line : readLines(CUSTOMERS_CSV)) {
            Customer c = Customer.fromCSV(line);
            if (c != null) list.add(c);
        }
        return list;
    }

    // ---- Save all Customers ----
    public static void saveCustomers(List<Customer> customers) {
        List<String> lines = new ArrayList<>();
        for (Customer c : customers) lines.add(c.toCSV());
        writeLines(CUSTOMERS_CSV, lines);
    }

    // ---- Load all Products ----
    public static List<Product> loadProducts() {
        List<Product> list = new ArrayList<>();
        for (String line : readLines(PRODUCTS_CSV)) {
            Product p = Product.fromCSV(line);
            if (p != null) list.add(p);
        }
        return list;
    }

    // ---- Save all Products ----
    public static void saveProducts(List<Product> products) {
        List<String> lines = new ArrayList<>();
        for (Product p : products) lines.add(p.toCSV());
        writeLines(PRODUCTS_CSV, lines);
    }

    // ---- Load all Orders ----
    public static List<Order> loadOrders() {
        List<Order> list = new ArrayList<>();
        for (String line : readLines(ORDERS_CSV)) {
            Order o = Order.fromCSV(line);
            if (o != null) list.add(o);
        }
        return list;
    }

    // ---- Save all Orders ----
    public static void saveOrders(List<Order> orders) {
        List<String> lines = new ArrayList<>();
        for (Order o : orders) lines.add(o.toCSV());
        writeLines(ORDERS_CSV, lines);
    }
}
