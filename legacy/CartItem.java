// ============================================================
// CartItem.java
// Represents one item in a customer's shopping cart.
// Simple data-holder class (no CSV persistence needed —
// cart is temporary until order is placed).
// ============================================================

public class CartItem {

    private String productId;
    private String productName;
    private int    quantity;
    private double priceEach;    // price at time of adding to cart

    public CartItem(String productId, String productName,
                    int quantity, double priceEach) {
        this.productId   = productId;
        this.productName = productName;
        this.quantity    = quantity;
        this.priceEach   = priceEach;
    }

    // ---- Getters ----
    public String getProductId()   { return productId;   }
    public String getProductName() { return productName; }
    public int    getQuantity()    { return quantity;    }
    public double getPriceEach()   { return priceEach;   }

    /** Total cost for this cart line */
    public double getLineTotal() {
        return priceEach * quantity;
    }

    // ---- Setter ----
    public void setQuantity(int quantity) { this.quantity = quantity; }

    /** Convert to a string stored inside the Order CSV field */
    public String toInlineCSV() {
        // productId:productName:quantity:priceEach
        return productId + ":" + productName + ":" + quantity + ":" + priceEach;
    }

    /** Parse from the inline format */
    public static CartItem fromInlineCSV(String s) {
        String[] p = s.split(":");
        if (p.length < 4) return null;
        try {
            return new CartItem(p[0], p[1],
                                Integer.parseInt(p[2]),
                                Double.parseDouble(p[3]));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public String getSummaryLine() {
        return String.format("  %-10s %-20s x%-4d @ $%-8.2f = $%.2f",
               productId, productName, quantity, priceEach, getLineTotal());
    }
}
