// ============================================================
// Customer.java
// Demonstrates:
//   INHERITANCE    — extends Entity
//   ENCAPSULATION  — private fields + getters/setters
//   POLYMORPHISM   — overrides toCSV(), displayInfo(), getSummary()
// ============================================================

public class Customer extends Entity {

    // ---- Private fields (Encapsulation) ----
    private String name;
    private String email;
    private String phone;
    private String address;
    private String password;   // stored as plain text for simplicity

    // ---- Constructor ----
    public Customer(String id, String name, String email,
                    String phone, String address, String password) {
        super(id);             // call Entity constructor to set id
        this.name     = name;
        this.email    = email;
        this.phone    = phone;
        this.address  = address;
        this.password = password;
    }

    // ---- Getters (Encapsulation) ----
    public String getName()     { return name;     }
    public String getEmail()    { return email;    }
    public String getPhone()    { return phone;    }
    public String getAddress()  { return address;  }
    public String getPassword() { return password; }

    // ---- Setters (Encapsulation) ----
    public void setName(String name)         { this.name     = name;     }
    public void setEmail(String email)       { this.email    = email;    }
    public void setPhone(String phone)       { this.phone    = phone;    }
    public void setAddress(String address)   { this.address  = address;  }
    public void setPassword(String password) { this.password = password; }

    // ---- Abstract method implementations (Polymorphism / Method Overriding) ----

    @Override
    public String toCSV() {
        // Format: id,name,email,phone,address,password
        return getId() + "," + name + "," + email + "," +
               phone   + "," + address + "," + password;
    }

    @Override
    public void displayInfo() {
        System.out.println("┌─────────────────────────────────────────┐");
        System.out.println("│           CUSTOMER DETAILS               │");
        System.out.println("├─────────────────────────────────────────┤");
        System.out.printf( "│  ID       : %-28s │%n", getId());
        System.out.printf( "│  Name     : %-28s │%n", name);
        System.out.printf( "│  Email    : %-28s │%n", email);
        System.out.printf( "│  Phone    : %-28s │%n", phone);
        System.out.printf( "│  Address  : %-28s │%n", address);
        System.out.println("└─────────────────────────────────────────┘");
    }

    @Override
    public String getSummary() {
        return String.format("%-10s %-20s %-25s %-15s", getId(), name, email, phone);
    }

    // ---- Parse from a CSV line ----
    public static Customer fromCSV(String line) {
        String[] parts = line.split(",", -1);
        if (parts.length < 6) return null;
        return new Customer(parts[0], parts[1], parts[2],
                            parts[3], parts[4], parts[5]);
    }
}
