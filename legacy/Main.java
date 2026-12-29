// ============================================================
// Main.java  —  Application entry point
// Full interactive console menu.
// Requirement #6: clear menu, runs until user exits.
//
// OOP CONCEPTS SUMMARY (for your defence):
//  ABSTRACTION  — Entity.java (abstract class with abstract methods)
//  INHERITANCE  — Customer, Product, Order all extend Entity
//  POLYMORPHISM — each subclass overrides toCSV(), displayInfo(),
//                 getSummary() differently
//  ENCAPSULATION— all fields are private; accessed via getters/setters
// ============================================================

public class Main {

    private static CustomerManager customerMgr;
    private static ProductManager  productMgr;
    private static OrderManager    orderMgr;

    private static Customer loggedInCustomer = null;  // null = not logged in

    public static void main(String[] args) {

        // Initialise file system and load data
        FileManager.init();
        customerMgr = new CustomerManager();
        productMgr  = new ProductManager();
        orderMgr    = new OrderManager(productMgr);

        UI.mainBanner();
        System.out.println("  Data loaded. Welcome!");

        boolean running = true;
        while (running) {
            try {
                showMainMenu();
                int choice = InputHelper.getMenuChoice(1, 4);
                switch (choice) {
                    case 1: customerMenu();  break;
                    case 2: productMenu();   break;
                    case 3: orderMenu();     break;
                    case 4:
                        System.out.println("\n  Thank you for using the Online Shopping System. Goodbye!");
                        running = false;
                        break;
                }
            } catch (Exception e) {
                // Requirement #8: exception handling to prevent crashes
                System.out.println("\n  [ERROR] Unexpected error: " + e.getMessage());
                System.out.println("  Returning to main menu...");
            }
        }
    }

    // ================================================================
    //  MAIN MENU
    // ================================================================
    private static void showMainMenu() {
        UI.mainBanner();
        String loginStatus = loggedInCustomer == null
            ? "Not logged in"
            : "Logged in as: " + loggedInCustomer.getName() + " (" + loggedInCustomer.getId() + ")";
        System.out.println("  Status: " + loginStatus);
        System.out.println();
        System.out.println("  1.  Customer Menu");
        System.out.println("  2.  Product Menu");
        System.out.println("  3.  Order & Cart Menu");
        System.out.println("  4.  Exit");
        System.out.println();
    }

    // ================================================================
    //  CUSTOMER MENU
    // ================================================================
    private static void customerMenu() {
        boolean back = false;
        while (!back) {
            UI.sectionHeader("CUSTOMER MENU");
            System.out.println("  1.  Register New Customer");
            System.out.println("  2.  Login");
            System.out.println("  3.  Logout");
            System.out.println("  4.  View All Customers");
            System.out.println("  5.  View Customer Detail");
            System.out.println("  6.  Search Customer");
            System.out.println("  7.  Update Customer");
            System.out.println("  8.  Delete Customer");
            System.out.println("  9.  Sort Customers");
            System.out.println("  10. Back to Main Menu");
            System.out.println();

            int choice = InputHelper.getMenuChoice(1, 10);
            System.out.println();

            switch (choice) {
                case 1:  customerMgr.registerCustomer();       break;
                case 2:  login();                              break;
                case 3:  logout();                             break;
                case 4:  customerMgr.displayAllCustomers();    break;
                case 5:  customerMgr.displayCustomerDetail();  break;
                case 6:  customerMgr.searchCustomer();         break;
                case 7:  customerMgr.updateCustomer();         break;
                case 8:  customerMgr.deleteCustomer();         break;
                case 9:  customerMgr.sortCustomers();          break;
                case 10: back = true;                          break;
            }

            if (!back) UI.pressEnter();
        }
    }

    // ================================================================
    //  PRODUCT MENU
    // ================================================================
    private static void productMenu() {
        boolean back = false;
        while (!back) {
            UI.sectionHeader("PRODUCT MENU");
            System.out.println("  1.  Add New Product");
            System.out.println("  2.  View All Products");
            System.out.println("  3.  View Available Products (In Stock)");
            System.out.println("  4.  View Product Detail");
            System.out.println("  5.  Search Product");
            System.out.println("  6.  Update Product");
            System.out.println("  7.  Delete Product");
            System.out.println("  8.  Sort Products");
            System.out.println("  9.  Back to Main Menu");
            System.out.println();

            int choice = InputHelper.getMenuChoice(1, 9);
            System.out.println();

            switch (choice) {
                case 1: productMgr.addProduct();               break;
                case 2: productMgr.displayAllProducts();       break;
                case 3: productMgr.displayAvailableProducts(); break;
                case 4: productMgr.displayProductDetail();     break;
                case 5: productMgr.searchProduct();            break;
                case 6: productMgr.updateProduct();            break;
                case 7: productMgr.deleteProduct();            break;
                case 8: productMgr.sortProducts();             break;
                case 9: back = true;                           break;
            }

            if (!back) UI.pressEnter();
        }
    }

    // ================================================================
    //  ORDER & CART MENU
    // ================================================================
    private static void orderMenu() {
        boolean back = false;
        while (!back) {
            UI.sectionHeader("ORDER & CART MENU");

            String cartCount = "(" + orderMgr.getCart().size() + " item(s) in cart)";
            String loginInfo = loggedInCustomer == null
                ? "[Not logged in]"
                : "[" + loggedInCustomer.getName() + "] " + cartCount;
            System.out.println("  " + loginInfo);
            System.out.println();

            System.out.println("  --- CART ---");
            System.out.println("  1.  Add Product to Cart");
            System.out.println("  2.  View Cart");
            System.out.println("  3.  Remove Item from Cart");
            System.out.println("  4.  Clear Cart");
            System.out.println("  5.  Place Order (Checkout)");
            System.out.println();
            System.out.println("  --- ORDER MANAGEMENT ---");
            System.out.println("  6.  View All Orders");
            System.out.println("  7.  View Order Detail");
            System.out.println("  8.  View My Order History");
            System.out.println("  9.  Search Orders");
            System.out.println("  10. Update Order Status");
            System.out.println("  11. Delete Order");
            System.out.println("  12. Sort Orders");
            System.out.println("  13. Back to Main Menu");
            System.out.println();

            int choice = InputHelper.getMenuChoice(1, 13);
            System.out.println();

            switch (choice) {
                case 1:
                    requireLogin();
                    if (loggedInCustomer != null) orderMgr.addToCart();
                    break;
                case 2:
                    orderMgr.viewCart();
                    break;
                case 3:
                    orderMgr.removeFromCart();
                    break;
                case 4:
                    if (InputHelper.confirm("  Clear entire cart?")) orderMgr.clearCart();
                    break;
                case 5:
                    requireLogin();
                    if (loggedInCustomer != null) orderMgr.placeOrder(loggedInCustomer);
                    break;
                case 6:
                    orderMgr.displayAllOrders();
                    break;
                case 7:
                    orderMgr.displayOrderDetail();
                    break;
                case 8:
                    requireLogin();
                    if (loggedInCustomer != null)
                        orderMgr.viewOrderHistory(loggedInCustomer.getId());
                    break;
                case 9:
                    orderMgr.searchOrder();
                    break;
                case 10:
                    orderMgr.updateOrderStatus();
                    break;
                case 11:
                    orderMgr.deleteOrder();
                    break;
                case 12:
                    orderMgr.sortOrders();
                    break;
                case 13:
                    back = true;
                    break;
            }

            if (!back) UI.pressEnter();
        }
    }

    // ================================================================
    //  LOGIN / LOGOUT helpers
    // ================================================================
    private static void login() {
        if (loggedInCustomer != null) {
            System.out.println("  Already logged in as: " + loggedInCustomer.getName());
            System.out.println("  Please logout first.");
            return;
        }
        UI.sectionHeader("CUSTOMER LOGIN");
        Customer c = customerMgr.login();
        if (c == null) {
            System.out.println("  [!] Invalid email or password.");
        } else {
            loggedInCustomer = c;
            System.out.println("  ✔ Welcome back, " + c.getName() + "!");
        }
    }

    private static void logout() {
        if (loggedInCustomer == null) {
            System.out.println("  You are not logged in.");
        } else {
            System.out.println("  ✔ Logged out: " + loggedInCustomer.getName());
            loggedInCustomer = null;
            orderMgr.clearCart();
        }
    }

    private static void requireLogin() {
        if (loggedInCustomer == null) {
            System.out.println("  [!] You must be logged in to do this.");
            System.out.println("  Please go to Customer Menu → Login first.");
        }
    }
}
