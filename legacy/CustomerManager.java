// ============================================================
// CustomerManager.java
// All CRUD + search + sort operations for Customer.
// Satisfies requirements: #1, #2, #3, #4, #5
// ============================================================

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CustomerManager {

    private List<Customer> customers;

    public CustomerManager() {
        this.customers = FileManager.loadCustomers();
    }

    // ---- Reload from file ----
    public void reload() {
        customers = FileManager.loadCustomers();
    }

    // ----------------------------------------------------------------
    // 1. REGISTER a new customer
    // ----------------------------------------------------------------
    public void registerCustomer() {
        UI.sectionHeader("REGISTER NEW CUSTOMER");

        String id    = IDGenerator.nextCustomerId(customers);
        String name  = InputHelper.getString ("  Full Name    : ");
        String email = InputHelper.getEmail  ("  Email        : ");

        // Check duplicate email
        for (Customer c : customers) {
            if (c.getEmail().equalsIgnoreCase(email)) {
                System.out.println("  [!] A customer with this email already exists.");
                return;
            }
        }

        String phone   = InputHelper.getPhone  ("  Phone        : ");
        String address = InputHelper.getString ("  Address      : ");
        String pass    = InputHelper.getString ("  Password     : ");

        Customer c = new Customer(id, name, email, phone, address, pass);
        customers.add(c);
        FileManager.saveCustomers(customers);

        System.out.println("\n  ✔ Customer registered successfully! ID: " + id);
    }

    // ----------------------------------------------------------------
    // 2. DISPLAY all customers
    // ----------------------------------------------------------------
    public void displayAllCustomers() {
        UI.sectionHeader("ALL CUSTOMERS");
        if (customers.isEmpty()) {
            System.out.println("  No customers registered yet.");
            return;
        }
        System.out.printf("  %-10s %-20s %-25s %-15s%n",
                          "ID", "Name", "Email", "Phone");
        UI.printLine(74);
        for (Customer c : customers) {
            System.out.println("  " + c.getSummary());
        }
        System.out.println("  Total: " + customers.size() + " customer(s).");
    }

    // ----------------------------------------------------------------
    // 3. DISPLAY single customer detail
    // ----------------------------------------------------------------
    public void displayCustomerDetail() {
        UI.sectionHeader("CUSTOMER DETAIL");
        String id = InputHelper.getString("  Enter Customer ID: ");
        Customer c = findById(id);
        if (c == null) {
            System.out.println("  [!] Customer not found.");
        } else {
            c.displayInfo();
        }
    }

    // ----------------------------------------------------------------
    // 4. SEARCH customers by name or email
    // ----------------------------------------------------------------
    public void searchCustomer() {
        UI.sectionHeader("SEARCH CUSTOMER");
        String keyword = InputHelper.getString("  Enter name or email to search: ").toLowerCase();

        List<Customer> results = new ArrayList<>();
        for (Customer c : customers) {
            if (c.getName().toLowerCase().contains(keyword) ||
                c.getEmail().toLowerCase().contains(keyword)) {
                results.add(c);
            }
        }

        if (results.isEmpty()) {
            System.out.println("  No customers found matching: " + keyword);
        } else {
            System.out.printf("  %-10s %-20s %-25s %-15s%n",
                              "ID", "Name", "Email", "Phone");
            UI.printLine(74);
            for (Customer c : results) {
                System.out.println("  " + c.getSummary());
            }
            System.out.println("  Found: " + results.size() + " result(s).");
        }
    }

    // ----------------------------------------------------------------
    // 5. UPDATE customer
    // ----------------------------------------------------------------
    public void updateCustomer() {
        UI.sectionHeader("UPDATE CUSTOMER");
        String id = InputHelper.getString("  Enter Customer ID to update: ");
        Customer c = findById(id);
        if (c == null) {
            System.out.println("  [!] Customer not found.");
            return;
        }

        System.out.println("  Leave blank to keep current value.");
        c.displayInfo();

        String name  = InputHelper.getOptionalString("  New Name    ", c.getName());
        String email = InputHelper.getOptionalString("  New Email   ", c.getEmail());
        String phone = InputHelper.getOptionalString("  New Phone   ", c.getPhone());
        String addr  = InputHelper.getOptionalString("  New Address ", c.getAddress());
        String pass  = InputHelper.getOptionalString("  New Password", c.getPassword());

        c.setName(name);
        c.setEmail(email);
        c.setPhone(phone);
        c.setAddress(addr);
        c.setPassword(pass);

        FileManager.saveCustomers(customers);
        System.out.println("  ✔ Customer updated successfully.");
    }

    // ----------------------------------------------------------------
    // 6. DELETE customer  (with confirmation — requirement #4)
    // ----------------------------------------------------------------
    public void deleteCustomer() {
        UI.sectionHeader("DELETE CUSTOMER");
        String id = InputHelper.getString("  Enter Customer ID to delete: ");
        Customer c = findById(id);
        if (c == null) {
            System.out.println("  [!] Customer not found.");
            return;
        }

        c.displayInfo();
        if (!InputHelper.confirm("  ⚠ Are you sure you want to delete this customer?")) {
            System.out.println("  Deletion cancelled.");
            return;
        }

        customers.remove(c);
        FileManager.saveCustomers(customers);
        System.out.println("  ✔ Customer deleted.");
    }

    // ----------------------------------------------------------------
    // 7. SORT customers
    // ----------------------------------------------------------------
    public void sortCustomers() {
        UI.sectionHeader("SORT CUSTOMERS");
        System.out.println("  Sort by:");
        System.out.println("  1. Name (A-Z)");
        System.out.println("  2. Name (Z-A)");
        System.out.println("  3. ID (ascending)");
        System.out.println("  4. ID (descending)");
        int choice = InputHelper.getMenuChoice(1, 4);

        List<Customer> sorted = new ArrayList<>(customers);
        switch (choice) {
            case 1: sorted.sort(Comparator.comparing(Customer::getName));                          break;
            case 2: sorted.sort(Comparator.comparing(Customer::getName).reversed());               break;
            case 3: sorted.sort(Comparator.comparing(Customer::getId));                            break;
            case 4: sorted.sort(Comparator.comparing(Customer::getId).reversed());                 break;
        }

        System.out.printf("%n  %-10s %-20s %-25s %-15s%n", "ID","Name","Email","Phone");
        UI.printLine(74);
        for (Customer c : sorted) System.out.println("  " + c.getSummary());
    }

    // ----------------------------------------------------------------
    // LOGIN helper (used by main menu)
    // ----------------------------------------------------------------
    public Customer login() {
        String email = InputHelper.getString("  Email    : ");
        String pass  = InputHelper.getString("  Password : ");
        for (Customer c : customers) {
            if (c.getEmail().equalsIgnoreCase(email) && c.getPassword().equals(pass))
                return c;
        }
        return null;
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------
    public Customer findById(String id) {
        for (Customer c : customers)
            if (c.getId().equalsIgnoreCase(id)) return c;
        return null;
    }

    public List<Customer> getAll() { return customers; }
}
