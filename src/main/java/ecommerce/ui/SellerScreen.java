package ecommerce.ui;

import ecommerce.AppException;
import ecommerce.dao.OrderDao;
import ecommerce.dao.ProductDao;
import ecommerce.model.Order;
import ecommerce.model.Product;
import ecommerce.model.User;

import java.math.BigDecimal;
import java.util.List;

/**
 * Seller's own products and sales history. OWNER: Person 2.
 * Ownership is enforced in SQL: update/delete only touch rows with this seller's id.
 */
public class SellerScreen {
    private static final String MAX_PRICE = "99999999.99";
    private final User user;
    private final ProductDao productDao = new ProductDao();
    private final OrderDao orderDao = new OrderDao();

    /** @param user logged-in seller */
    public SellerScreen(User user) { this.user = user; }

    /** Table of own active products. */
    public void listOwnProducts() {
        List<Product> own = productDao.findBySeller(user.getUserId());
        if (own.isEmpty()) { ConsoleUI.info("You have no products yet."); } else { ProductScreen.printTable(own); }
    }

    /** Form for a new product. */
    public void addProduct() {
        requireSeller();
        Product.Category[] cats = Product.Category.values();
        for (int i = 0; i < cats.length; i++) { ConsoleUI.option(i + 1, cats[i].getDisplayName()); }
        int c = InputHelper.readInt("Category (1-3, 0 = back): ", 0, cats.length);
        if (c == 0) { return; }
        Product p = Product.create(cats[c - 1]);
        p.setSellerId(user.getUserId());
        String name = InputHelper.readNonEmpty("Name (max 150 characters, 0 = back): ");
        if (name == null) { return; }
        p.setName(limit(name));
        p.setPrice(InputHelper.readDecimal("Price excl. VAT (e.g. 149.90): ", "0.01", MAX_PRICE, null));
        p.setCondition(InputHelper.readInt("Condition [1] New  [2] Second-hand: ", 1, 2) == 1
                ? Product.Condition.NEW : Product.Condition.SECOND_HAND);
        p.setVatRate(InputHelper.readDecimal("VAT % (0-100, ENTER = " + p.getDefaultVatRate() + "): ",
                "0", "100", p.getDefaultVatRate()));
        p.setStockQuantity(InputHelper.readInt("Stock quantity (0-1000000): ", 0, 1_000_000));
        if (!InputHelper.confirm("Save '" + p.getName() + "' for " + ConsoleUI.money(p.getPriceWithVat()) + " incl. VAT?")) {
            ConsoleUI.info("Cancelled.");
            return;
        }
        productDao.insert(p);
        ConsoleUI.success("Product #" + p.getProductId() + " added.");
    }

    /** Edit an own product; ENTER keeps each current value. */
    public void updateProduct() {
        Product p = pickOwnProduct("update");
        if (p == null) { return; }
        p.setName(limit(InputHelper.readOrKeep("Name", p.getName())));
        p.setPrice(InputHelper.readDecimal("Price excl. VAT [" + p.getPrice() + "] (ENTER = keep): ", "0.01", MAX_PRICE, p.getPrice()));
        int cond = InputHelper.readInt("Condition [1] New [2] Second-hand [" + (p.getCondition() == Product.Condition.NEW ? 1 : 2)
                + "] (ENTER = keep): ", 1, 2, p.getCondition() == Product.Condition.NEW ? 1 : 2);
        p.setCondition(cond == 1 ? Product.Condition.NEW : Product.Condition.SECOND_HAND);
        p.setVatRate(InputHelper.readDecimal("VAT % [" + p.getVatRate() + "] (ENTER = keep): ", "0", "100", p.getVatRate()));
        p.setStockQuantity(InputHelper.readInt("Stock [" + p.getStockQuantity() + "] (ENTER = keep): ",
                0, 1_000_000, p.getStockQuantity()));
        if (!productDao.update(p, user.getUserId())) { throw new AppException("You can only update your own products."); }
        ConsoleUI.success("Product #" + p.getProductId() + " updated.");
    }

    /** Delete an own product after confirmation. */
    public void deleteProduct() {
        Product p = pickOwnProduct("delete");
        if (p == null) { return; }
        if (!InputHelper.confirm("Really delete '" + p.getName() + "'?")) { ConsoleUI.info("Cancelled."); return; }
        if (!productDao.delete(p.getProductId(), user.getUserId())) { throw new AppException("You can only delete your own products."); }
        ConsoleUI.success("Product deleted.");
    }

    /** Lines sold from this seller's products. */
    public void salesHistory() {
        List<Order.Item> sales = orderDao.findSalesBySeller(user.getUserId());
        if (sales.isEmpty()) { ConsoleUI.info("No sales yet."); return; }
        String fmt = "%-7s %-30s %5s %14s %14s%n";
        System.out.print(ConsoleUI.BOLD + ConsoleUI.CYAN);
        System.out.printf(fmt, "Order", "Product", "Qty", "Unit price", "Total(+VAT)");
        System.out.print(ConsoleUI.RESET);
        BigDecimal revenue = BigDecimal.ZERO;
        int units = 0;
        for (Order.Item i : sales) {
            System.out.printf(fmt, "#" + i.orderId(), ConsoleUI.pad(i.productName(), 30), i.quantity(),
                    ConsoleUI.money(i.unitPrice()), ConsoleUI.money(i.lineTotal()));
            revenue = revenue.add(i.lineTotal());
            units += i.quantity();
        }
        ConsoleUI.success(units + " unit(s) sold, revenue " + ConsoleUI.money(revenue));
    }

    private Product pickOwnProduct(String action) {
        requireSeller();
        List<Product> own = productDao.findBySeller(user.getUserId());
        if (own.isEmpty()) { ConsoleUI.info("You have no products yet."); return null; }
        ProductScreen.printTable(own);
        while (true) {
            int id = InputHelper.readInt("Product ID to " + action + " (0 = back): ", 0, Integer.MAX_VALUE);
            if (id == 0) { return null; }
            for (Product p : own) { if (p.getProductId() == id) { return p; } }
            ConsoleUI.error("Product #" + id + " is not one of your products.");
        }
    }

    private void requireSeller() {
        if (!user.canSell()) { throw new AppException("Only approved sellers can manage products."); }
    }

    private static String limit(String s) { return s.length() > 150 ? s.substring(0, 150) : s; }
}
