# End-to-End Test Checklist (WampServer + VS Code)

Run through these checks once before your live defense after importing `db/schema.sql` and `db/seed.sql` into phpMyAdmin.

## A. Database & Startup
- [ ] WampServer tray icon is **green**.
- [ ] `online_shopping_db` exists in phpMyAdmin with **7 tables** (`users`, `categories`, `products`, `cart_items`, `orders`, `order_items`, `payments`).
- [ ] Pressing **F5** (or running `mvn compile exec:java`) opens `LoginFrame` with green footer status: `DB Connected: online_shopping_db`.
- [ ] `mvn test` passes all **21/21** JUnit 5 tests.

## B. Authentication, Recovery & RBAC
- [ ] Sign in with wrong password → shows clear error message.
- [ ] **Create Account (Sign Up)** with invalid email / weak password / mismatched confirm → blocked with validation message.
- [ ] Register a new customer → succeeds and assigns next code (`C003`).
- [ ] **Forgot Password?** → enter `john@example.com` → displays `"What city were you born in?"` → answer `addis ababa` (lowercase works) → reset password → login with new password.
- [ ] Customer login opens `CustomerFrame` (no Admin controls visible).
- [ ] Admin login (`admin@shop.et` / `Admin@123`) opens `AdminFrame`.

## C. Customer Storefront Flows
- [ ] Search by name, filter by **Category**, set **Min/Max price**, toggle **In Stock Only**, and try different **Sort** options.
- [ ] Verify out-of-stock item (`P004 Bluetooth Headphones`) shows `"Out of Stock"` with disabled **Add to Cart**.
- [ ] Add `P003 Mechanical Keyboard` (stock = `4`) → try adding `5` → blocked with clear stock error.
- [ ] Switch to **Shopping Cart** tab → badge updates live, **Update Quantity** works, **Remove Selected** shows confirmation dialog.
- [ ] Confirm **Order Summary** math:
  - Subtotal below `ETB 5,000.00` (after discount) adds `ETB 150.00` delivery fee.
  - Subtotal at/above `ETB 5,000.00` (after discount) shows `ETB 0.00` delivery fee.
- [ ] **Checkout** with `TELEBIRR` without reference code → blocked. Enter a reference code → succeeds, clears cart, reduces stock in DB, and opens **ReceiptDialog**.
- [ ] Export receipt as `.html` and `.txt` → verify files open cleanly in browser/editor.
- [ ] **My Orders & Payments** tab shows the new order and matching payment record.
- [ ] Cancel a `PENDING` or `CONFIRMED` order → verify stock is restored in **Browse Products** and payment becomes `REFUNDED` (if paid) or `FAILED` (if pending COD).
- [ ] Update profile details and change password in **My Profile**.

## D. Admin Console Flows
- [ ] **Dashboard** KPI cards match DB totals; **Low / Out-of-Stock** table shows `P003` (4) and `P004` (0) and `P010` (3).
- [ ] Top bar displays `⚠ Low/Out of Stock: 3` updated by the background daemon thread (`BackgroundMonitor`).
- [ ] **Products & Images**: add a new product and upload a `.png` or `.jpg` image → confirm file appears inside `images/` and displays in **both** Admin and Customer views.
- [ ] Edit a product with a duplicate name → blocked. Delete a product referenced in `order_items` → friendly FK message suggesting marking it inactive. Delete a newly added unreferenced product → confirmation prompt appears and image file is removed.
- [ ] **Customers & Users**: try deactivating/deleting your own admin account → blocked. Deactivate a test customer → confirm they cannot sign in until reactivated.
- [ ] **Orders & Payments**: filter by status, sort by total, update a `COD` order to `DELIVERED` → confirm payment auto-updates to `PAID`.
- [ ] **Reports & Export**: generate all 5 reports and click **Export CSV** → open CSV in Excel/VS Code and verify columns & values.
