// ============================================================
// Product.java
// Demonstrates:
//   INHERITANCE    — extends Entity
//   ENCAPSULATION  — private fields + getters/setters
//   POLYMORPHISM   — overrides toCSV(), displayInfo(), getSummary()
// ============================================================

public class Product extends Entity {

    // ---- Private fields (Encapsulation) ----
    private String  name;
    private String  category;
    private double  price;
    private int     stock;
    private String  description;
    private double  discountPercent;   // e.g. 10.0 means 10% off

    // ---- Constructor ----
    public Product(String id, String name, String category,
                   double price, int stock, String description,
                   double discountPercent) {
        super(id);
        this.name            = name;
        this.category        = category;
        this.price           = price;
        this.stock           = stock;
        this.description     = description;
        this.discountPercent = discountPercent;
    }

    // ---- Getters ----
    public String getName()             { return name;            }
    public String getCategory()         { return category;        }
    public double getPrice()            { return price;           }
    public int    getStock()            { return stock;           }
    public String getDescription()      { return description;     }
    public double getDiscountPercent()  { return discountPercent; }

    /** Returns the final price after applying discount */
    public double getDiscountedPrice() {
        return price * (1.0 - discountPercent / 100.0);
    }

    // ---- Setters ----
    public void setName(String name)                       { this.name            = name;            }
    public void setCategory(String category)               { this.category        = category;        }
    public void setPrice(double price)                     { this.price           = price;           }
    public void setStock(int stock)                        { this.stock           = stock;           }
    public void setDescription(String description)         { this.description     = description;     }
    public void setDiscountPercent(double discountPercent) { this.discountPercent = discountPercent; }

    /** Reduce stock by quantity (called when order is placed) */
    public boolean reduceStock(int qty) {
        if (qty > stock) return false;
        stock -= qty;
        return true;
    }

    /** Restore stock (called when order is cancelled/deleted) */
    public void restoreStock(int qty) {
        stock += qty;
    }

    // ---- Abstract method implementations (Polymorphism) ----

    @Override
    public String toCSV() {
        // id,name,category,price,stock,description,discountPercent
        return getId() + "," + name + "," + category + "," +
               price   + "," + stock + "," + description + "," + discountPercent;
    }

    @Override
    public void displayInfo() {
        System.out.println("┌─────────────────────────────────────────┐");
        System.out.println("│            PRODUCT DETAILS               │");
        System.out.println("├─────────────────────────────────────────┤");
        System.out.printf( "│  ID          : %-25s │%n", getId());
        System.out.printf( "│  Name        : %-25s │%n", name);
        System.out.printf( "│  Category    : %-25s │%n", category);
        System.out.printf( "│  Price       : $%-24.2f │%n", price);
        System.out.printf( "│  Discount    : %-24.1f%% │%n", discountPercent);
        System.out.printf( "│  Final Price : $%-24.2f │%n", getDiscountedPrice());
        System.out.printf( "│  Stock       : %-25d │%n", stock);
        System.out.printf( "│  Description : %-25s │%n", description);
        System.out.println("└─────────────────────────────────────────┘");
    }

    @Override
    public String getSummary() {
        String discStr = discountPercent > 0
            ? String.format("$%.2f (%.0f%% off)", getDiscountedPrice(), discountPercent)
            : String.format("$%.2f", price);
        return String.format("%-10s %-20s %-12s %-20s %-6d",
               getId(), name, category, discStr, stock);
    }

    // ---- Parse from CSV line ----
    public static Product fromCSV(String line) {
        String[] p = line.split(",", -1);
        if (p.length < 7) return null;
        try {
            return new Product(p[0], p[1], p[2],
                               Double.parseDouble(p[3]),
                               Integer.parseInt(p[4]),
                               p[5],
                               Double.parseDouble(p[6]));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
