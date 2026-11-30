package ecommerce.ui;

import ecommerce.AppException;
import ecommerce.dao.CartDao;
import ecommerce.dao.ProductDao;
import ecommerce.model.Product;
import ecommerce.model.User;

import java.util.List;

/** Browse / search / sort products and add them to the cart. OWNER: Person 2. */
public class ProductScreen {
    private final User user;
    private final ProductDao productDao = new ProductDao();
    private final CartDao cartDao = new CartDao();

    /** @param user logged-in user */
    public ProductScreen(User user) { this.user = user; }

    /** Search by name, sort by name/price/rating (asc/desc), then add products to the cart. */
    public void browse() {
        String keyword = InputHelper.readLine("Search by name (ENTER = all products, 0 = back): ");
        if (InputHelper.BACK.equals(keyword)) { return; }
        System.out.println("Sort by:  [1] Name  [2] Price  [3] Rating");
        ProductDao.SortField sort = ProductDao.SortField.values()[InputHelper.readInt("Your choice (1-3): ", 1, 3) - 1];
        System.out.println("Order:    [1] Ascending  [2] Descending");
        boolean ascending = InputHelper.readInt("Your choice (1-2): ", 1, 2) == 1;

        List<Product> products = productDao.search(keyword, sort, ascending);
        if (products.isEmpty()) { ConsoleUI.info("No products found for '" + keyword + "'."); return; }
        printTable(products);

        while (true) {
            int id = InputHelper.readInt("\nProduct ID to add to cart (0 = back): ", 0, Integer.MAX_VALUE);
            if (id == 0) { return; }
            Product p = products.stream().filter(x -> x.getProductId() == id).findFirst().orElse(null);
            if (p == null) { ConsoleUI.error("Product #" + id + " is not in the list above."); continue; }
            try {
                addToCart(p);
            } catch (AppException e) {
                ConsoleUI.error(e.getMessage());
            }
        }
    }

    private void addToCart(Product p) {
        if (p.getSellerId() == user.getUserId()) { throw new AppException("You cannot buy your own product."); }
        int available = p.getStockQuantity() - cartDao.quantityOf(user.getUserId(), p.getProductId());
        if (available <= 0) { throw new AppException("No more stock available for '" + p.getName() + "'."); }
        int qty = InputHelper.readInt("Quantity (1-" + available + ", 0 = cancel): ", 0, available);
        if (qty == 0) { return; }
        cartDao.add(user.getUserId(), p.getProductId(), qty);
        ConsoleUI.success(qty + " x " + p.getName() + " added to your cart.");
    }

    /**
     * Prints products as a colored table (prices include VAT in the "Total" column).
     *
     * @param products rows
     */
    public static void printTable(List<Product> products) {
        String fmt = "%-4s %-28s %-22s %-11s %12s %4s %14s %5s %-9s %-16s%n";
        System.out.print(ConsoleUI.BOLD + ConsoleUI.CYAN);
        System.out.printf(fmt, "ID", "Name", "Category", "Condition", "Price", "VAT", "Total(+VAT)", "Stock", "Rating", "Seller");
        System.out.print(ConsoleUI.RESET);
        System.out.println(ConsoleUI.paint(ConsoleUI.GRAY, "─".repeat(133)));
        for (Product p : products) {
            String rating = p.getRatingCount() == 0 ? "-" : "★" + p.getAvgRating() + " (" + p.getRatingCount() + ")";
            String row = String.format(fmt, p.getProductId(), ConsoleUI.pad(p.getName(), 28),
                    p.getCategory().getDisplayName(), p.getCondition() == Product.Condition.NEW ? "New" : "Second-hand",
                    ConsoleUI.money(p.getPrice()), p.getVatRate().stripTrailingZeros().toPlainString() + "%",
                    ConsoleUI.money(p.getPriceWithVat()), p.getStockQuantity(), rating, ConsoleUI.pad(p.getSellerName(), 16));
            String color = !p.isActive() ? ConsoleUI.GRAY : p.getStockQuantity() == 0 ? ConsoleUI.RED : "";
            System.out.print(color.isEmpty() ? row : ConsoleUI.paint(color, row));
        }
        System.out.println(ConsoleUI.paint(ConsoleUI.GRAY, products.size() + " product(s)"
                + "   red = out of stock, gray = deleted"));
    }
}
