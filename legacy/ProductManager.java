// ============================================================
// ProductManager.java
// All CRUD + search + sort operations for Product.
// ============================================================

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ProductManager {

    private List<Product> products;

    public ProductManager() {
        this.products = FileManager.loadProducts();
    }

    public void reload() { products = FileManager.loadProducts(); }

    // ----------------------------------------------------------------
    // 1. ADD product
    // ----------------------------------------------------------------
    public void addProduct() {
        UI.sectionHeader("ADD NEW PRODUCT");

        String id   = IDGenerator.nextProductId(products);
        String name = InputHelper.getString("  Product Name   : ");

        // Duplicate name check
        for (Product p : products) {
            if (p.getName().equalsIgnoreCase(name)) {
                System.out.println("  [!] A product with this name already exists.");
                return;
            }
        }

        String category = InputHelper.getString      ("  Category       : ");
        double price    = InputHelper.getPositiveDouble("  Price ($)      : ");
        int    stock    = InputHelper.getNonNegativeInt ("  Stock qty      : ");
        String desc     = InputHelper.getString        ("  Description    : ");
        double discount = InputHelper.getDiscount      ("  Discount (%)   : ");

        Product p = new Product(id, name, category, price, stock, desc, discount);
        products.add(p);
        FileManager.saveProducts(products);
        System.out.println("  ✔ Product added! ID: " + id);
    }

    // ----------------------------------------------------------------
    // 2. DISPLAY all products
    // ----------------------------------------------------------------
    public void displayAllProducts() {
        UI.sectionHeader("ALL PRODUCTS");
        if (products.isEmpty()) {
            System.out.println("  No products available.");
            return;
        }
        System.out.printf("  %-10s %-20s %-12s %-20s %-6s%n",
                          "ID", "Name", "Category", "Price", "Stock");
        UI.printLine(72);
        for (Product p : products) {
            System.out.println("  " + p.getSummary());
        }
        System.out.println("  Total: " + products.size() + " product(s).");
    }

    // ----------------------------------------------------------------
    // 3. DISPLAY available products only (stock > 0)
    // ----------------------------------------------------------------
    public void displayAvailableProducts() {
        UI.sectionHeader("AVAILABLE PRODUCTS (IN STOCK)");
        boolean any = false;
        System.out.printf("  %-10s %-20s %-12s %-20s %-6s%n",
                          "ID", "Name", "Category", "Price", "Stock");
        UI.printLine(72);
        for (Product p : products) {
            if (p.getStock() > 0) {
                System.out.println("  " + p.getSummary());
                any = true;
            }
        }
        if (!any) System.out.println("  No products currently in stock.");
    }

    // ----------------------------------------------------------------
    // 4. DISPLAY detail of single product
    // ----------------------------------------------------------------
    public void displayProductDetail() {
        UI.sectionHeader("PRODUCT DETAIL");
        String id = InputHelper.getString("  Enter Product ID: ");
        Product p = findById(id);
        if (p == null) System.out.println("  [!] Product not found.");
        else           p.displayInfo();
    }

    // ----------------------------------------------------------------
    // 5. SEARCH products by name or category
    // ----------------------------------------------------------------
    public void searchProduct() {
        UI.sectionHeader("SEARCH PRODUCT");
        String kw = InputHelper.getString("  Enter name or category: ").toLowerCase();

        List<Product> results = new ArrayList<>();
        for (Product p : products)
            if (p.getName().toLowerCase().contains(kw) ||
                p.getCategory().toLowerCase().contains(kw))
                results.add(p);

        if (results.isEmpty()) {
            System.out.println("  No products found for: " + kw);
        } else {
            System.out.printf("  %-10s %-20s %-12s %-20s %-6s%n",
                              "ID","Name","Category","Price","Stock");
            UI.printLine(72);
            for (Product p : results) System.out.println("  " + p.getSummary());
            System.out.println("  Found: " + results.size() + " result(s).");
        }
    }

    // ----------------------------------------------------------------
    // 6. UPDATE product
    // ----------------------------------------------------------------
    public void updateProduct() {
        UI.sectionHeader("UPDATE PRODUCT");
        String id = InputHelper.getString("  Enter Product ID to update: ");
        Product p = findById(id);
        if (p == null) {
            System.out.println("  [!] Product not found.");
            return;
        }

        System.out.println("  Leave blank to keep current value.");
        p.displayInfo();

        String name  = InputHelper.getOptionalString("  New Name       ", p.getName());
        String cat   = InputHelper.getOptionalString("  New Category   ", p.getCategory());
        String desc  = InputHelper.getOptionalString("  New Description", p.getDescription());

        // Price
        System.out.print("  New Price [$" + p.getPrice() + "]: ");
        String priceIn = InputHelper.getRawLine("");
        if (!priceIn.isEmpty()) {
            try {
                double v = Double.parseDouble(priceIn);
                if (v > 0) p.setPrice(v);
                else System.out.println("  [!] Invalid price kept — using old value.");
            } catch (NumberFormatException e) {
                System.out.println("  [!] Invalid — keeping old price.");
            }
        }

        // Stock
        System.out.print("  New Stock [" + p.getStock() + "]: ");
        String stockIn = InputHelper.getRawLine("");
        if (!stockIn.isEmpty()) {
            try {
                int v = Integer.parseInt(stockIn);
                if (v >= 0) p.setStock(v);
                else System.out.println("  [!] Negative stock not allowed — kept old value.");
            } catch (NumberFormatException e) {
                System.out.println("  [!] Invalid — keeping old stock.");
            }
        }

        // Discount
        System.out.print("  New Discount % [" + p.getDiscountPercent() + "]: ");
        String discIn = InputHelper.getRawLine("");
        if (!discIn.isEmpty()) {
            try {
                double v = Double.parseDouble(discIn);
                if (v >= 0 && v <= 100) p.setDiscountPercent(v);
                else System.out.println("  [!] Must be 0-100 — keeping old value.");
            } catch (NumberFormatException e) {
                System.out.println("  [!] Invalid — keeping old discount.");
            }
        }

        p.setName(name);
        p.setCategory(cat);
        p.setDescription(desc);

        FileManager.saveProducts(products);
        System.out.println("  ✔ Product updated.");
    }

    // ----------------------------------------------------------------
    // 7. DELETE product
    // ----------------------------------------------------------------
    public void deleteProduct() {
        UI.sectionHeader("DELETE PRODUCT");
        String id = InputHelper.getString("  Enter Product ID to delete: ");
        Product p = findById(id);
        if (p == null) {
            System.out.println("  [!] Product not found.");
            return;
        }
        p.displayInfo();
        if (!InputHelper.confirm("  ⚠ Are you sure you want to delete this product?")) {
            System.out.println("  Deletion cancelled.");
            return;
        }
        products.remove(p);
        FileManager.saveProducts(products);
        System.out.println("  ✔ Product deleted.");
    }

    // ----------------------------------------------------------------
    // 8. SORT products
    // ----------------------------------------------------------------
    public void sortProducts() {
        UI.sectionHeader("SORT PRODUCTS");
        System.out.println("  Sort by:");
        System.out.println("  1. Name (A-Z)");
        System.out.println("  2. Name (Z-A)");
        System.out.println("  3. Price (low to high)");
        System.out.println("  4. Price (high to low)");
        System.out.println("  5. Stock (low to high)");
        System.out.println("  6. Stock (high to low)");
        System.out.println("  7. Category (A-Z)");
        int choice = InputHelper.getMenuChoice(1, 7);

        List<Product> sorted = new ArrayList<>(products);
        switch (choice) {
            case 1: sorted.sort(Comparator.comparing(Product::getName));                              break;
            case 2: sorted.sort(Comparator.comparing(Product::getName).reversed());                  break;
            case 3: sorted.sort(Comparator.comparingDouble(Product::getDiscountedPrice));             break;
            case 4: sorted.sort(Comparator.comparingDouble(Product::getDiscountedPrice).reversed()); break;
            case 5: sorted.sort(Comparator.comparingInt(Product::getStock));                         break;
            case 6: sorted.sort(Comparator.comparingInt(Product::getStock).reversed());              break;
            case 7: sorted.sort(Comparator.comparing(Product::getCategory));                         break;
        }

        System.out.printf("%n  %-10s %-20s %-12s %-20s %-6s%n",
                          "ID","Name","Category","Price","Stock");
        UI.printLine(72);
        for (Product p : sorted) System.out.println("  " + p.getSummary());
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------
    public Product findById(String id) {
        for (Product p : products)
            if (p.getId().equalsIgnoreCase(id)) return p;
        return null;
    }

    public List<Product> getAll() { return products; }
}
