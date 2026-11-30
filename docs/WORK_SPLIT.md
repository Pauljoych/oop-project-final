# Work Split - 4 People (internal team note, NOT the README)

> README.md must be written by you yourselves (spec: not AI-generated).

## 0. Setup

**Shared remote DB (team):** copy `.env.example` to `.env` in the project root and fill in the
values from the group chat. The remote DB already has the schema and seed data - do NOT run
`01_schema.sql` against it (it drops all tables).

**Local DB (graders / offline):** no `.env` needed, the course defaults are used:
```bash
mysql -u root -p < sql/00_create_db_user.sql      # once, creates myuser/1234
mysql -u myuser -p1234 < sql/01_schema.sql
mysql -u myuser -p1234 < sql/02_seed.sql
```

Run: `mvn compile exec:java` (or run `ecommerce.Main` from IntelliJ; working directory = project root).
Users: `cust/cust`, `sell/sell`, `admin/admin`.

**Ready-made builds (GitHub Actions):** every push to `main` builds them; open the repo's
*Actions* tab -> latest "Build" run -> *Artifacts*. Pushing a tag (`git tag v1.0 && git push origin v1.0`)
also publishes them under *Releases*.
- `ecommerce-windows`: no Java needed. Put a `.env` next to `ecommerce.exe`, then double-click `start.bat`
  (best in Windows Terminal; old `cmd.exe` on Windows 10 may show color codes as text).
- `ecommerce-jar`: any OS with Java 17+: `java -jar ecommerce.jar` (with `.env` in the same folder).
- Local build: `mvn package` -> `target/ecommerce.jar`.

**Status: all features are implemented and tested end-to-end** (all 3 roles, invalid input,
checkout rollback, ownership checks, SQL injection, Turkish characters).

> Scope = only what the PDF asks for. No extra features.

## 1. Structure (simple: 3 layers, 41 files)

```
ecommerce/            Main (app loop), AppException (the only exception), PasswordHasher
ecommerce/model/      User -> Customer -> Seller/Admin, Product -> 3 categories,
                      Coupon -> Percentage/Fixed, Cart (+ price rules), Order, ActionRecord
ecommerce/dao/        SQL only: Database, UserDao, ProductDao, CartDao, OrderDao,
                      CouponDao, ActionHistoryDao (undo), StatisticsDao
ecommerce/ui/         Menus (Login/Customer/Seller/Admin) + one Screen per feature.
                      Screens read input, call DAOs, print results (no service layer).
```

Shared files (tell the team before changing): `Database` (connection + query helpers),
`PasswordHasher`, `InputHelper`, `ConsoleUI`, all menus, all models.

## 2. Ownership (for the demo video: each person explains and demos these parts)

### 👤 Person 1 - Auth, Account, Undo, Look & Feel
- `UserDao`: `isTaken`, `insert`, `updateField`
- `AuthScreen.register` (validate with `InputHelper.readMatching`)
- `AccountScreen`: settings, change password, **undo with confirm (y/n)**, apply for seller
- `ActionHistoryDao`: `insert`, `findUndoable`, `markUndone`
- Optional: nicer animations in `ConsoleUI.startupAnimation/shutdownAnimation`
- Demo topics: encapsulation, password hashing, undo, validation

### 👤 Person 2 - Products & Seller
- `ProductDao`: `search` (by name + **sort by name/price/rating asc/desc**), `findBySeller`, `findAll`, `insert`, `update`, `delete`
- `ProductScreen.browse` + `printTable` (**do `printTable` first**, P4 reuses it)
- `SellerScreen` (all), `OrderDao.findSalesBySeller`
- Demo topics: abstract `Product` + subclasses, `Product.create`, SQL injection prevention (`SortField` whitelist, ownership in `WHERE seller_id = ?`)

### 👤 Person 3 - Cart, Checkout, Coupons, Orders
- `Cart` price rules (VAT, shipping, free-shipping threshold, coupon)
- `CartDao` (all), `ProductDao.decreaseStock`, `CouponDao` (all)
- `OrderDao.checkout` - **single JDBC transaction**, rollback on insufficient stock
- `OrderDao`: `findByCustomer`, `useSpin`
- `CartScreen`, `OrderScreen` (history, wheel, coupons)
- Demo topics: polymorphism `Coupon.calculateDiscount`, transactions, BigDecimal for money

### 👤 Person 4 - Admin, Ratings, Statistics, Deliverables
- `UserDao`: `updateRoleAndStatus`, `findAll`
- `AdminScreen`: approve/reject, view users/products, **undo own admin actions**
- `ProductDao.rate`, `OrderDao.hasPurchased`, `RatingScreen`
- `StatisticsDao` + `StatisticsScreen` (seller + system)
- Deliverables coordinator: `mvn javadoc:javadoc`, `mysqldump` export, video, zip checklist
- Demo topics: menu inheritance (`AdminMenu extends CustomerMenu`), role checks, aggregate SQL

## 3. Cross-person dependencies

| Needs | From | Workaround until ready |
|---|---|---|
| P4 `AdminScreen.viewProducts` | P2 `ProductScreen.printTable` | print simple list |
| P4 rating needs an order | P3 checkout | insert a test order manually in MySQL |
| P2 "add to cart" in browse | P3 `CartDao.add` | - |
| P4 admin undo / approve log | P1 `ActionHistoryDao` | P1 does `ActionHistoryDao` on day 1 |
| P1 apply for seller | P4 `UserDao.updateRoleAndStatus` | P4 does it on day 1 |

## 4. Git workflow
- `main` protected; each person works on `feature/p1-auth`, `feature/p2-products`, ...
- Only edit files you own (owner is in each class Javadoc). Shared files → tell the group first.
- Pull `main` daily; small PRs; every class & public method needs Javadoc (`@param`, `@return`, `@throws`).

## 5. Rules everyone follows
1. **Only `PreparedStatement` with `?`** - never concatenate user input into SQL.
2. **Every input through `InputHelper`** - it never throws on bad input.
3. Money is `BigDecimal`, never `double`.
4. On a rule violation throw `new AppException("clear message")`; the menu shows it and continues.
5. Show input format hints, e.g. `Price (e.g. 149.90, 0 = back):`.

## 6. Timeline (deadline 7 Dec 2026 10:00)
| Date | Goal |
|---|---|
| 1 Dec | Everyone runs the app & logs in; P1 `ActionHistoryDao`, P2 `printTable`/`search` |
| 3 Dec | All TODOs implemented |
| 4-5 Dec | Integration testing on all 3 roles, invalid-input tests, Turkish characters |
| 6 Dec | Javadoc, SQL export, video (≤ 8 min), README (written by you) |
| 7 Dec 10:00 | Upload (every member uploads the **same** zip) |
