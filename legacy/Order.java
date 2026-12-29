// ============================================================
// Order.java
// Demonstrates:
//   INHERITANCE    — extends Entity
//   ENCAPSULATION  — private fields + getters/setters
//   POLYMORPHISM   — overrides toCSV(), displayInfo(), getSummary()
// ============================================================

import java.util.ArrayList;
import java.util.List;

public class Order extends Entity {

    // ---- Possible order statuses ----
    public static final String STATUS_PENDING   = "PENDING";
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_CANCELLED = "CANCELLED";
    public static final String STATUS_DELIVERED = "DELIVERED";

    // ---- Private fields (Encapsulation) ----
    private String         customerId;
    private String         customerName;
    private List<CartItem> items;
    private double         totalCost;
    private String         status;
    private String         orderDate;
    private String         shippingAddress;

    // ---- Constructor ----
    public Order(String id, String customerId, String customerName,
                 List<CartItem> items, double totalCost,
                 String status, String orderDate, String shippingAddress) {
        super(id);
        this.customerId      = customerId;
        this.customerName    = customerName;
        this.items           = items;
        this.totalCost       = totalCost;
        this.status          = status;
        this.orderDate       = orderDate;
        this.shippingAddress = shippingAddress;
    }

    // ---- Getters ----
    public String         getCustomerId()      { return customerId;      }
    public String         getCustomerName()    { return customerName;    }
    public List<CartItem> getItems()           { return items;           }
    public double         getTotalCost()       { return totalCost;       }
    public String         getStatus()          { return status;          }
    public String         getOrderDate()       { return orderDate;       }
    public String         getShippingAddress() { return shippingAddress; }

    // ---- Setters ----
    public void setStatus(String status)               { this.status          = status;          }
    public void setShippingAddress(String address)     { this.shippingAddress = address;         }
    public void setTotalCost(double totalCost)         { this.totalCost       = totalCost;       }
    public void setCustomerName(String customerName)   { this.customerName    = customerName;    }

    // ---- Abstract method implementations (Polymorphism) ----

    @Override
    public String toCSV() {
        // Items are serialised as pipe-separated inline records
        // id,customerId,customerName,items(pipe-sep),totalCost,status,orderDate,shippingAddress
        StringBuilder itemsStr = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) itemsStr.append("|");
            itemsStr.append(items.get(i).toInlineCSV());
        }
        return getId() + "," + customerId + "," + customerName + "," +
               itemsStr + "," + totalCost + "," + status + "," +
               orderDate + "," + shippingAddress;
    }

    @Override
    public void displayInfo() {
        System.out.println("┌─────────────────────────────────────────────────┐");
        System.out.println("│                 ORDER DETAILS                    │");
        System.out.println("├─────────────────────────────────────────────────┤");
        System.out.printf( "│  Order ID       : %-30s │%n", getId());
        System.out.printf( "│  Customer       : %-30s │%n", customerName + " (" + customerId + ")");
        System.out.printf( "│  Date           : %-30s │%n", orderDate);
        System.out.printf( "│  Status         : %-30s │%n", status);
        System.out.printf( "│  Ship To        : %-30s │%n", shippingAddress);
        System.out.println("├─────────────────────────────────────────────────┤");
        System.out.println("│  ITEMS                                           │");
        System.out.println("│  ProdID     Name                 Qty  Price  Sub │");
        System.out.println("├─────────────────────────────────────────────────┤");
        for (CartItem ci : items) {
            System.out.println("│" + ci.getSummaryLine() + "│");
        }
        System.out.println("├─────────────────────────────────────────────────┤");
        System.out.printf( "│  TOTAL COST     : $%-29.2f │%n", totalCost);
        System.out.println("└─────────────────────────────────────────────────┘");
    }

    @Override
    public String getSummary() {
        return String.format("%-10s %-12s %-20s %-12s $%-10.2f %s",
               getId(), orderDate, customerName, status, totalCost,
               "(" + items.size() + " item(s))");
    }

    // ---- Parse from CSV line ----
    public static Order fromCSV(String line) {
        // Split on comma, but items field contains colons and pipes — safe to split on 8 parts
        String[] p = line.split(",", 8);
        if (p.length < 8) return null;
        try {
            String orderId      = p[0];
            String custId       = p[1];
            String custName     = p[2];
            String itemsRaw     = p[3];
            double total        = Double.parseDouble(p[4]);
            String status       = p[5];
            String date         = p[6];
            String address      = p[7];

            List<CartItem> items = new ArrayList<>();
            if (!itemsRaw.isEmpty()) {
                for (String seg : itemsRaw.split("\\|")) {
                    CartItem ci = CartItem.fromInlineCSV(seg);
                    if (ci != null) items.add(ci);
                }
            }
            return new Order(orderId, custId, custName, items,
                             total, status, date, address);
        } catch (Exception e) {
            return null;
        }
    }
}
