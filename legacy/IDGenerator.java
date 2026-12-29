// ============================================================
// IDGenerator.java
// Generates unique IDs for customers, products, and orders.
// Each ID is a prefix + zero-padded number: C001, P001, O001
// ============================================================

import java.util.List;

public class IDGenerator {

    public static String nextCustomerId(List<Customer> customers) {
        int max = 0;
        for (Customer c : customers) {
            try {
                int num = Integer.parseInt(c.getId().substring(1));
                if (num > max) max = num;
            } catch (Exception ignored) {}
        }
        return String.format("C%03d", max + 1);
    }

    public static String nextProductId(List<Product> products) {
        int max = 0;
        for (Product p : products) {
            try {
                int num = Integer.parseInt(p.getId().substring(1));
                if (num > max) max = num;
            } catch (Exception ignored) {}
        }
        return String.format("P%03d", max + 1);
    }

    public static String nextOrderId(List<Order> orders) {
        int max = 0;
        for (Order o : orders) {
            try {
                int num = Integer.parseInt(o.getId().substring(1));
                if (num > max) max = num;
            } catch (Exception ignored) {}
        }
        return String.format("O%03d", max + 1);
    }
}
