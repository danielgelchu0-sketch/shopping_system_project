// ============================================================
// OrderManager.java
// Cart management, order placement, order history,
// search, update, delete, sort — all order operations.
// ============================================================

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class OrderManager {

    private List<Order>    orders;
    private List<CartItem> cart;          // temporary in-memory cart

    private ProductManager productManager;

    public OrderManager(ProductManager productManager) {
        this.productManager = productManager;
        this.orders         = FileManager.loadOrders();
        this.cart           = new ArrayList<>();
    }

    public void reload() { orders = FileManager.loadOrders(); }

    // ================================================================
    //  CART OPERATIONS
    // ================================================================

    // ---- Add product to cart ----
    public void addToCart() {
        UI.sectionHeader("ADD TO CART");
        productManager.displayAvailableProducts();

        String pid = InputHelper.getString("  Enter Product ID to add: ");
        Product p  = productManager.findById(pid);

        if (p == null) {
            System.out.println("  [!] Product not found.");
            return;
        }
        if (p.getStock() == 0) {
            System.out.println("  [!] This product is out of stock.");
            return;
        }

        int qty = InputHelper.getPositiveInt("  Quantity: ");
        if (qty > p.getStock()) {
            System.out.println("  [!] Only " + p.getStock() + " unit(s) in stock.");
            return;
        }

        // Check if already in cart — increase quantity
        for (CartItem ci : cart) {
            if (ci.getProductId().equals(pid)) {
                int newQty = ci.getQuantity() + qty;
                if (newQty > p.getStock()) {
                    System.out.println("  [!] Cart already has " + ci.getQuantity() +
                                       " unit(s). Total would exceed stock (" + p.getStock() + ").");
                    return;
                }
                ci.setQuantity(newQty);
                System.out.printf("  ✔ Updated cart: %s x%d%n", p.getName(), newQty);
                return;
            }
        }

        cart.add(new CartItem(pid, p.getName(), qty, p.getDiscountedPrice()));
        System.out.printf("  ✔ Added to cart: %s x%d  @ $%.2f each%n",
                          p.getName(), qty, p.getDiscountedPrice());
    }

    // ---- View current cart ----
    public void viewCart() {
        UI.sectionHeader("MY CART");
        if (cart.isEmpty()) {
            System.out.println("  Your cart is empty.");
            return;
        }
        System.out.printf("  %-10s %-20s %-5s %-10s %-10s%n",
                          "ProdID", "Name", "Qty", "Price", "Subtotal");
        UI.printLine(60);
        double total = 0;
        for (CartItem ci : cart) {
            System.out.println("  " + ci.getSummaryLine());
            total += ci.getLineTotal();
        }
        UI.printLine(60);
        System.out.printf("  TOTAL: $%.2f%n", total);
    }

    // ---- Remove item from cart ----
    public void removeFromCart() {
        UI.sectionHeader("REMOVE FROM CART");
        if (cart.isEmpty()) { System.out.println("  Cart is empty."); return; }
        viewCart();
        String pid = InputHelper.getString("  Enter Product ID to remove: ");
        CartItem toRemove = null;
        for (CartItem ci : cart) {
            if (ci.getProductId().equalsIgnoreCase(pid)) { toRemove = ci; break; }
        }
        if (toRemove == null) { System.out.println("  [!] Item not found in cart."); return; }
        cart.remove(toRemove);
        System.out.println("  ✔ Item removed from cart.");
    }

    // ---- Clear entire cart ----
    public void clearCart() {
        cart.clear();
        System.out.println("  Cart cleared.");
    }

    // ================================================================
    //  PLACE ORDER (checkout)
    // ================================================================
    public void placeOrder(Customer customer) {
        UI.sectionHeader("PLACE ORDER");
        if (cart.isEmpty()) {
            System.out.println("  [!] Your cart is empty. Add items first.");
            return;
        }

        viewCart();

        // Calculate total
        double total = 0;
        for (CartItem ci : cart) total += ci.getLineTotal();

        String address = InputHelper.getOptionalString(
            "  Shipping address", customer.getAddress());

        System.out.printf("%n  Order Total  : $%.2f%n", total);
        System.out.printf(  "  Ship To      : %s%n",    address);

        if (!InputHelper.confirm("  Confirm and place this order?")) {
            System.out.println("  Order cancelled.");
            return;
        }

        // Reduce product stock
        boolean stockOk = true;
        for (CartItem ci : cart) {
            Product p = productManager.findById(ci.getProductId());
            if (p == null || !p.reduceStock(ci.getQuantity())) {
                System.out.println("  [!] Stock issue with: " + ci.getProductName() + ". Order aborted.");
                // Restore any stocks already reduced
                for (CartItem rolled : cart) {
                    if (rolled == ci) break;
                    Product rp = productManager.findById(rolled.getProductId());
                    if (rp != null) rp.restoreStock(rolled.getQuantity());
                }
                stockOk = false;
                break;
            }
        }
        if (!stockOk) return;

        // Save updated stock
        FileManager.saveProducts(productManager.getAll());

        String orderId = IDGenerator.nextOrderId(orders);
        String date    = LocalDate.now().toString();

        Order order = new Order(orderId, customer.getId(), customer.getName(),
                                new ArrayList<>(cart), total,
                                Order.STATUS_CONFIRMED, date, address);
        orders.add(order);
        FileManager.saveOrders(orders);

        cart.clear();

        System.out.println("\n  ✔ Order placed successfully!");
        System.out.println("  Order ID : " + orderId);
        System.out.printf( "  Total    : $%.2f%n", total);
        order.displayInfo();
    }

    // ================================================================
    //  VIEW ORDER HISTORY for a specific customer
    // ================================================================
    public void viewOrderHistory(String customerId) {
        UI.sectionHeader("ORDER HISTORY");
        boolean found = false;
        System.out.printf("  %-10s %-12s %-20s %-12s %-12s%n",
                          "Order ID", "Date", "Customer", "Status", "Total");
        UI.printLine(70);
        for (Order o : orders) {
            if (o.getCustomerId().equalsIgnoreCase(customerId)) {
                System.out.println("  " + o.getSummary());
                found = true;
            }
        }
        if (!found) System.out.println("  No orders found for this customer.");
    }

    // ================================================================
    //  DISPLAY ALL ORDERS (admin)
    // ================================================================
    public void displayAllOrders() {
        UI.sectionHeader("ALL ORDERS");
        if (orders.isEmpty()) { System.out.println("  No orders placed yet."); return; }
        System.out.printf("  %-10s %-12s %-20s %-12s %-12s%n",
                          "Order ID", "Date", "Customer", "Status", "Total");
        UI.printLine(70);
        for (Order o : orders) System.out.println("  " + o.getSummary());
        System.out.println("  Total: " + orders.size() + " order(s).");
    }

    // ================================================================
    //  DISPLAY ORDER DETAIL
    // ================================================================
    public void displayOrderDetail() {
        UI.sectionHeader("ORDER DETAIL");
        String id = InputHelper.getString("  Enter Order ID: ");
        Order o   = findById(id);
        if (o == null) System.out.println("  [!] Order not found.");
        else           o.displayInfo();
    }

    // ================================================================
    //  SEARCH orders by customer name, ID, or status
    // ================================================================
    public void searchOrder() {
        UI.sectionHeader("SEARCH ORDER");
        String kw = InputHelper.getString("  Enter Order ID, customer name, or status: ").toLowerCase();

        List<Order> results = new ArrayList<>();
        for (Order o : orders) {
            if (o.getId().toLowerCase().contains(kw)             ||
                o.getCustomerName().toLowerCase().contains(kw)   ||
                o.getStatus().toLowerCase().contains(kw)         ||
                o.getCustomerId().toLowerCase().contains(kw)) {
                results.add(o);
            }
        }

        if (results.isEmpty()) {
            System.out.println("  No orders found for: " + kw);
        } else {
            System.out.printf("  %-10s %-12s %-20s %-12s %-12s%n",
                              "Order ID","Date","Customer","Status","Total");
            UI.printLine(70);
            for (Order o : results) System.out.println("  " + o.getSummary());
            System.out.println("  Found: " + results.size() + " result(s).");
        }
    }

    // ================================================================
    //  UPDATE order status
    // ================================================================
    public void updateOrderStatus() {
        UI.sectionHeader("UPDATE ORDER STATUS");
        String id = InputHelper.getString("  Enter Order ID to update: ");
        Order o   = findById(id);
        if (o == null) { System.out.println("  [!] Order not found."); return; }

        o.displayInfo();
        System.out.println("\n  Select new status:");
        System.out.println("  1. PENDING");
        System.out.println("  2. CONFIRMED");
        System.out.println("  3. DELIVERED");
        System.out.println("  4. CANCELLED");
        int choice = InputHelper.getMenuChoice(1, 4);

        String[] statuses = { Order.STATUS_PENDING, Order.STATUS_CONFIRMED,
                              Order.STATUS_DELIVERED, Order.STATUS_CANCELLED };
        String newStatus = statuses[choice - 1];

        // If cancelling — restore stock
        if (newStatus.equals(Order.STATUS_CANCELLED) &&
            !o.getStatus().equals(Order.STATUS_CANCELLED)) {
            if (InputHelper.confirm("  Cancelling will restore product stock. Continue?")) {
                for (CartItem ci : o.getItems()) {
                    Product p = productManager.findById(ci.getProductId());
                    if (p != null) p.restoreStock(ci.getQuantity());
                }
                FileManager.saveProducts(productManager.getAll());
            } else {
                System.out.println("  Update cancelled.");
                return;
            }
        }

        o.setStatus(newStatus);
        FileManager.saveOrders(orders);
        System.out.println("  ✔ Order status updated to: " + newStatus);
    }

    // ================================================================
    //  DELETE order
    // ================================================================
    public void deleteOrder() {
        UI.sectionHeader("DELETE ORDER");
        String id = InputHelper.getString("  Enter Order ID to delete: ");
        Order o   = findById(id);
        if (o == null) { System.out.println("  [!] Order not found."); return; }

        o.displayInfo();
        if (!InputHelper.confirm("  ⚠ Are you sure you want to delete this order?")) {
            System.out.println("  Deletion cancelled.");
            return;
        }

        // Restore stock if not cancelled already
        if (!o.getStatus().equals(Order.STATUS_CANCELLED)) {
            if (InputHelper.confirm("  Restore product stock for deleted order?")) {
                for (CartItem ci : o.getItems()) {
                    Product p = productManager.findById(ci.getProductId());
                    if (p != null) p.restoreStock(ci.getQuantity());
                }
                FileManager.saveProducts(productManager.getAll());
            }
        }

        orders.remove(o);
        FileManager.saveOrders(orders);
        System.out.println("  ✔ Order deleted.");
    }

    // ================================================================
    //  SORT orders
    // ================================================================
    public void sortOrders() {
        UI.sectionHeader("SORT ORDERS");
        System.out.println("  Sort by:");
        System.out.println("  1. Date (newest first)");
        System.out.println("  2. Date (oldest first)");
        System.out.println("  3. Total cost (high to low)");
        System.out.println("  4. Total cost (low to high)");
        System.out.println("  5. Status (A-Z)");
        System.out.println("  6. Customer name (A-Z)");
        int choice = InputHelper.getMenuChoice(1, 6);

        List<Order> sorted = new ArrayList<>(orders);
        switch (choice) {
            case 1: sorted.sort(Comparator.comparing(Order::getOrderDate).reversed()); break;
            case 2: sorted.sort(Comparator.comparing(Order::getOrderDate));            break;
            case 3: sorted.sort(Comparator.comparingDouble(Order::getTotalCost).reversed()); break;
            case 4: sorted.sort(Comparator.comparingDouble(Order::getTotalCost));      break;
            case 5: sorted.sort(Comparator.comparing(Order::getStatus));               break;
            case 6: sorted.sort(Comparator.comparing(Order::getCustomerName));         break;
        }

        System.out.printf("%n  %-10s %-12s %-20s %-12s %-12s%n",
                          "Order ID","Date","Customer","Status","Total");
        UI.printLine(70);
        for (Order o : sorted) System.out.println("  " + o.getSummary());
    }

    // ================================================================
    //  Helpers
    // ================================================================
    public Order findById(String id) {
        for (Order o : orders)
            if (o.getId().equalsIgnoreCase(id)) return o;
        return null;
    }

    public List<Order> getAll()    { return orders; }
    public List<CartItem> getCart() { return cart;  }
}
