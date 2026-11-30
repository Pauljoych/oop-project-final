package ecommerce.ui;

import ecommerce.AppException;
import ecommerce.dao.OrderDao;
import ecommerce.dao.ProductDao;
import ecommerce.model.Product;
import ecommerce.model.User;

import java.util.List;

/** Rate purchased products (1-5 stars; rating again replaces the old score). OWNER: Person 4. */
public class RatingScreen {
    private final User user;
    private final OrderDao orderDao = new OrderDao();
    private final ProductDao productDao = new ProductDao();

    /** @param user logged-in user */
    public RatingScreen(User user) { this.user = user; }

    /** Pick a bought product and give it 1-5 stars. */
    public void rate() {
        List<Product> bought = productDao.findPurchasedBy(user.getUserId());
        if (bought.isEmpty()) { ConsoleUI.info("You can only rate products you have bought."); return; }
        ProductScreen.printTable(bought);
        int id = InputHelper.readInt("Product ID to rate (0 = back): ", 0, Integer.MAX_VALUE);
        if (id == 0) { return; }
        if (!orderDao.hasPurchased(user.getUserId(), id)) { throw new AppException("You can only rate products you have bought."); }
        int score = InputHelper.readInt("Your rating (1-5 stars, 0 = back): ", 0, 5);
        if (score == 0) { return; }
        productDao.rate(user.getUserId(), id, score);
        ConsoleUI.success("Thank you! " + "★".repeat(score) + "☆".repeat(5 - score));
    }
}
