# Project Defense Guide — Online Shopping System (Group 8)

**Haramaya University — Advanced Programming Course Project (20%)**  
Use this guide to walk instructors through your upgraded **Java 21 + Swing (FlatLaf) + MySQL (JDBC)** desktop application.

---

## 1. Database ER Diagram (`online_shopping_db`)

```mermaid
erDiagram
    USERS ||--o{ CART_ITEMS : "holds"
    USERS ||--o{ ORDERS : "places"
    USERS ||--o{ PAYMENTS : "makes"
    CATEGORIES ||--o{ PRODUCTS : "classifies"
    PRODUCTS ||--o{ CART_ITEMS : "added to"
    PRODUCTS ||--o{ ORDER_ITEMS : "referenced by"
    ORDERS ||--|{ ORDER_ITEMS : "contains"
    ORDERS ||--o| PAYMENTS : "paid via"

    USERS {
        int id PK
        varchar user_code UK
        varchar full_name
        varchar email UK
        varchar phone
        varchar address
        varchar password_hash
        enum role "ADMIN | CUSTOMER"
        varchar security_question
        varchar security_answer_hash
        boolean active
    }
    CATEGORIES {
        int id PK
        varchar name UK
        varchar description
    }
    PRODUCTS {
        int id PK
        varchar product_code UK
        int category_id FK
        varchar name UK
        text description
        decimal price "CHECK > 0"
        decimal discount_percent "CHECK 0..100"
        int stock "CHECK >= 0"
        varchar image_path
        boolean active
    }
    CART_ITEMS {
        int id PK
        int user_id FK
        int product_id FK
        int quantity "CHECK > 0"
    }
    ORDERS {
        int id PK
        varchar order_code UK
        int user_id FK
        decimal subtotal
        decimal discount_total
        decimal tax_amount
        decimal delivery_fee
        decimal total_cost
        enum status
        varchar shipping_address
        timestamp order_date
    }
    ORDER_ITEMS {
        int id PK
        int order_id FK
        int product_id FK
        varchar product_name_snapshot
        decimal unit_price_snapshot
        decimal discount_snapshot
        int quantity
        decimal line_total
    }
    PAYMENTS {
        int id PK
        varchar payment_code UK
        int order_id FK
        int user_id FK
        decimal amount
        enum method
        enum status
        varchar reference_code
        timestamp paid_at
    }
```

---

## 2. Requirements Traceability (PDF → Code)

### General Requirements (Page 1)
| Requirement | Where It Is Implemented |
| :--- | :--- |
| Java Swing GUI | `com.shopping.ui.{auth,customer,admin,components}` with FlatLaf styling |
| MySQL + JDBC | `db/schema.sql`, `db/seed.sql`, `DatabaseConfig`, `com.shopping.dao.impl.*` (`PreparedStatement` + `try-with-resources`) |
| Sign Up, Sign In, Forgot Password & RBAC | `LoginFrame`, `SignUpDialog`, `ForgotPasswordDialog`, `AuthService`, `SessionContext`, polymorphic `Admin`/`Customer` permissions |
| CRUD, Search, Sort & Delete Confirmation | `ProductMgmtPanel`, `CustomerMgmtPanel`, `OrderMgmtPanel`, `UiTheme.confirmDelete(...)`, whitelisted `ProductSort`/`OrderSort` enums |
| Validation & Feedback | `ValidationUtil`, `ServiceException`, `UiTheme.showInfo/showWarning/showError` |
| Image Upload, Store & Display | `ImageUtil` + `ProductMgmtPanel` (`JFileChooser` PNG/JPG/GIF upload into `images/`) + `CatalogPanel` preview |
| OOP + Multithreading | `Entity` → `User` → `Admin`/`Customer`; DAO interfaces; `AsyncTask` (`SwingWorker`) and `BackgroundMonitor` (daemon `ScheduledExecutorService`) |
| Modular Design & Exceptions | Layered packages (`config`, `model`, `dao`, `service`, `ui`, `util`), `DataAccessException`, `ServiceException` |
| DB Consistency & Transactions | `CHECK`/`UNIQUE`/`FK` constraints in `schema.sql`; atomic `commit()`/`rollback()` in `OrderService.placeOrder`, `cancelOrder`, `updateOrderStatus` |

### Group 8 Specific Requirements (Page 5)
1. **Self-registration, login, profile & password recovery:** `SignUpDialog`, `LoginFrame`, `ProfilePanel`, `ForgotPasswordDialog`
2. **Product management (with image, price, stock, category):** `ProductMgmtPanel`, `ProductService`, `ImageUtil`
3. **Browse & search (name, category, price, availability):** `CatalogPanel` → `JdbcProductDao.search(...)`
4. **Shopping cart (add, update quantity, remove):** `CartPanel`, `CartService`, `JdbcCartDao` (DB-persisted per customer)
5. **Place orders from cart:** `CheckoutDialog` → `OrderService.placeOrder(...)`
6. **Auto-calculate totals (discount, 15% VAT, delivery fee):** `PricingUtil.calculateOrderTotals(...)` (free delivery ≥ `ETB 5,000.00`)
7. **Manage orders (view, update status, cancel):** `OrderMgmtPanel`, `CustomerOrdersPanel`, `OrderService`
8. **Stock management & prevent overselling:** `CHECK (stock >= 0)`, `CartService` combined check, `JdbcProductDao.decrementStockIfAvailable(...)` (`WHERE stock >= ?`)
9. **Payments & receipts:** `payments` table, `PaymentMethod`/`PaymentStatus`, `ReceiptService`, `ReceiptDialog` (HTML/TXT export + Print)
10. **Customer order history, payment records & status:** `CustomerOrdersPanel`
11. **Display customer, product, cart, order & payment info:** Dedicated Swing tables and detail views across Customer and Admin frames
12. **Authorized management:** Every admin action checks `SessionContext.requireAdmin()` in the service layer (not only hidden UI buttons!)
13. **Reports (products, stock, orders, sales, revenue):** `ReportsPanel`, `ReportService` (+ CSV export)

---

## 3. OOP & Advanced Programming Talking Points

- **Encapsulation:** Every model keeps fields `private` with getters/setters; passwords are never stored in plain text (salted `PBKDF2WithHmacSHA256` via `PasswordUtil`).
- **Abstraction:** `Entity` and `User` are abstract base classes; `UserDao`, `ProductDao`, `CartDao`, `OrderDao`, `PaymentDao`, and `CategoryDao` are interfaces decoupling services from JDBC.
- **Inheritance:** `Admin extends User`, `Customer extends User`, `User extends Entity`, `Product extends Entity`, `Category extends Entity`, `Order extends Entity`, `Payment extends Entity`.
- **Polymorphism:**
  - `Admin` and `Customer` override `getRole()`, `canManageCatalog()`, `canManageAllOrders()`, `canManageUsers()`, and `canViewReports()`.
  - `Entity` subclasses override `getEntityType()`, `getDisplayTitle()`, and `getSummary()`.
- **Multithreading:**
  - `AsyncTask` wraps `SwingWorker` so all JDBC queries, image loading, receipt exports, and report generation run **off the Swing Event Dispatch Thread (EDT)** so the UI never freezes.
  - `BackgroundMonitor` runs a daemon `ScheduledExecutorService` polling low-stock items every 30 seconds in `AdminFrame`, pushing badge updates safely onto the EDT via `SwingUtilities.invokeLater(...)`.
- **Transactions & Concurrency Safety:**
  - Checkout disables auto-commit (`conn.setAutoCommit(false)`), runs conditional atomic SQL (`UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?`), inserts order + item snapshots + payment, clears cart, and calls `commit()` — or `rollback()` on any error so stock and orders can never drift out of sync.
- **Historical Data Integrity:** `order_items` stores snapshots of product name, unit price, and discount so changing a product later never corrupts past receipts.
- **Security:** `PreparedStatement` everywhere; `ProductSort` and `OrderSort` whitelist `ORDER BY` clauses to prevent SQL injection; salted PBKDF2 hashes with constant-time `MessageDigest.isEqual`.

---

## 4. Likely Defense Questions & Short Answers

1. **Why switch from CSV files to MySQL?**  
   CSV breaks on delimiters (`,`, `:`, `|`), has no foreign keys or constraints, and cannot execute atomic multi-table transactions. MySQL + InnoDB gives referential integrity, fast indexed search, and `commit()`/`rollback()`.
2. **What happens if two customers try to buy the last item simultaneously?**  
   The SQL update uses `WHERE id = ? AND stock >= ?` inside a transaction. Only one update affects `1` row; the second affects `0` rows, throws `ServiceException`, and rolls back cleanly.
3. **Why use `BigDecimal` instead of `double` for money?**  
   Binary floating-point `double` introduces rounding errors (e.g., `0.1 + 0.2 != 0.3`). `BigDecimal` with `RoundingMode.HALF_UP` guarantees exact ETB cents for discounts, 15% VAT, and totals.
4. **Why store product images on disk instead of `BLOB`?**  
   Keeping images in `images/` with relative paths in MySQL keeps database size small, makes backups faster, avoids loading megabytes over JDBC on table queries, and lets you inspect uploaded files easily.
5. **Where do you prevent SQL injection?**  
   All user values are bound via `PreparedStatement` `?` placeholders, and `ORDER BY` clauses come exclusively from the `ProductSort` and `OrderSort` enums.
6. **How is RBAC enforced?**  
   Both at the UI level (`LoginFrame` routes `ADMIN` → `AdminFrame`, `CUSTOMER` → `CustomerFrame`) **and** in the service layer (`SessionContext.requireAdmin()`).

---

## 5. GitHub Team Collaboration Workflow

The assignment grades individual contributions from GitHub commit history. Suggested branch split:

```text
main                       <- Always compiles & runs cleanly for demo
├── feat/db-config-utils   <- Member 1: schema.sql, seed.sql, DatabaseConfig, PasswordUtil, PricingUtil
├── feat/models-daos       <- Member 2: model/, dao/, dao/impl/
├── feat/auth-profile      <- Member 3: AuthService, SessionContext, Login/SignUp/Forgot/Profile UI
├── feat/catalog-cart      <- Member 4: ProductService, CartService, CatalogPanel, CartPanel, ImageUtil
└── feat/orders-reports    <- Member 5: OrderService, ReceiptService, ReportService, Admin Dashboard/Reports
```

Each member should commit directly from their own GitHub account on their branch and open a Pull Request into `main`.
