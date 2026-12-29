# Online Shopping (Product Ordering) System — Group 8

**Haramaya University — Advanced Programming Course Project**  
Upgraded from the Year-1 console/CSV OOP project (archived in `legacy/`) into a **Java 21 + Swing (FlatLaf) + MySQL (JDBC)** desktop application designed for **VS Code** and **WampServer**.

## Prerequisites

- **JDK 21** (installed and on `PATH`)
- **Apache Maven 3.8+** (`mvn -version`)
- **VS Code** with the **Extension Pack for Java** (`vscjava.vscode-java-pack`)
- **WampServer** (MySQL 8+ or MariaDB 10.2+)

## 1. Set Up the Database in WampServer (phpMyAdmin)

1. Start **WampServer** and wait until the tray icon turns **green**.
2. Open your browser and go to `http://localhost/phpmyadmin`.
3. Log in with username `root` and an empty password (WampServer default).
4. Open the **Import** tab and import **`db/schema.sql`**.
5. Import **`db/seed.sql`** to populate sample accounts, categories, products, and orders.

> **Port Note:** On some WampServer installations, **MariaDB** uses port `3306` and **MySQL** uses port `3307`. Left-click the WampServer tray icon → **MySQL** to check which port MySQL listens on.  
> If your port or password differs from the defaults, copy `src/main/resources/db.properties.example` to `src/main/resources/db.local.properties` (Git-ignored) and edit it there.

## 2. Default Seed Accounts (for Testing)

| Role | Email | Password | Security Question / Answer |
| :--- | :--- | :--- | :--- |
| **ADMIN** | `admin@shop.et` | `Admin@123` | What is the name of your university? → `Haramaya` |
| **CUSTOMER** | `john@example.com` | `Pass@123` | What city were you born in? → `Addis Ababa` |
| **CUSTOMER** | `sara@example.com` | `Pass@123` | What is your favorite color? → `Blue` |

## 3. Open & Run in VS Code

1. Open the `shopping_system/` folder in VS Code (`File → Open Folder...`).
2. Wait a few seconds for VS Code Java/Maven to import `pom.xml` and download dependencies (`mysql-connector-j`, `flatlaf`, `junit-jupiter`).
3. Run the app either by:
   - Pressing **F5** (uses `.vscode/launch.json` → `Run Online Shopping System`), **or**
   - Running in the VS Code terminal:
     ```bash
     mvn compile exec:java
     ```
4. Run unit tests:
   ```bash
   mvn test
   ```

## 4. Business Defaults (`AppConfig.java`)

- **Currency:** `ETB` (Ethiopian Birr)
- **VAT:** `15%` applied after product discounts
- **Delivery Fee:** `ETB 150.00` flat fee (**Free** for orders of `ETB 5,000.00` or more after discount)
- **Product Images:** Stored locally in `images/` with relative paths saved in MySQL
- **Password Recovery:** Offline security question + salted PBKDF2 hashed answer
- **Low-Stock Alerts:** Background daemon thread (`BackgroundMonitor`) polls every 30s off the EDT

## 5. Project Structure (Phases 1–4 Complete)

```text
shopping_system/
├── pom.xml                  # Maven build (Java 21, MySQL Connector/J, FlatLaf, JUnit 5)
├── .vscode/                 # VS Code settings, launch config, recommended extensions
├── db/
│   ├── schema.sql           # 7 normalized tables with PK/FK/CHECK constraints
│   └── seed.sql             # Sample admin/customers, categories, products & orders
├── images/                  # Uploaded product images
├── legacy/                  # Archived Year-1 console/CSV Java project
└── src/
    ├── main/
    │   ├── java/com/shopping/
    │   │   ├── Main.java            # Launches FlatLaf LoginFrame on EDT
    │   │   ├── config/              # AppConfig, DatabaseConfig
    │   │   ├── model/               # Entity -> User (Admin/Customer), Category, Product, CartItem, Order, OrderItem, Payment, enums
    │   │   ├── dao/                 # DAO interfaces, DataAccessException & impl/ (JDBC DAOs)
    │   │   ├── service/             # AuthService, ProductService, CartService, OrderService, ReceiptService, ReportService, ServiceRegistry
    │   │   ├── ui/
    │   │   │   ├── auth/            # LoginFrame, SignUpDialog, ForgotPasswordDialog
    │   │   │   ├── customer/        # CustomerFrame, CatalogPanel, CartPanel, CheckoutDialog, CustomerOrdersPanel, ProfilePanel
    │   │   │   ├── admin/           # AdminFrame, DashboardPanel, ProductMgmtPanel, CustomerMgmtPanel, OrderMgmtPanel, ReportsPanel
    │   │   │   └── components/      # UiTheme, AsyncTask (SwingWorker), ReceiptDialog
    │   │   └── util/                # PasswordUtil, ValidationUtil, PricingUtil, ImageUtil, SessionContext, BackgroundMonitor
    │   └── resources/               # db.properties, db.properties.example
    └── test/java/com/shopping/      # 21 JUnit 5 tests (models, services, utils)
```

## 6. Next Step — Phase 5

- End-to-end testing on your local WampServer instance (import `schema.sql` + `seed.sql` and test every Admin/Customer flow)
- Optional: initialize Git/GitHub branches per team member and add a Mermaid ER diagram + OOP/multithreading defense sheet
