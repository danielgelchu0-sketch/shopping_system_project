// ============================================================
// Entity.java  —  Abstract base class (Abstraction)
// All main classes (Customer, Product, Order) extend this.
// Demonstrates: ABSTRACTION (abstract class + abstract methods)
// ============================================================

public abstract class Entity {

    // Every entity has a unique ID  (Encapsulation: private)
    private String id;

    // Constructor
    public Entity(String id) {
        this.id = id;
    }

    // Getter / Setter  (Encapsulation)
    public String getId()           { return id; }
    public void   setId(String id)  { this.id = id; }

    // -------------------------------------------------------
    // Abstract methods — every subclass MUST implement these
    // This enforces a contract across all entity types
    // -------------------------------------------------------

    /** Return a CSV line representing this object */
    public abstract String toCSV();

    /** Display this object's details in a formatted way */
    public abstract void displayInfo();

    /** Return a short summary line (used in lists) */
    public abstract String getSummary();
}
