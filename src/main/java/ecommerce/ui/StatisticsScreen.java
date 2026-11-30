package ecommerce.ui;

import ecommerce.AppException;
import ecommerce.dao.StatisticsDao;
import ecommerce.model.User;

import java.util.Map;

/** Seller and system statistics. OWNER: Person 4. */
public class StatisticsScreen {
    private final User user;
    private final StatisticsDao statisticsDao = new StatisticsDao();

    /** @param user logged-in seller or admin */
    public StatisticsScreen(User user) { this.user = user; }

    /** The seller's own numbers. */
    public void sellerStats() {
        if (!user.canSell()) { throw new AppException("Only sellers have seller statistics."); }
        print("MY SALES STATISTICS", statisticsDao.sellerSummary(user.getUserId()));
    }

    /** Numbers for the whole shop (admin only). */
    public void systemStats() {
        if (!user.isAdmin()) { throw new AppException("Only admins can see system statistics."); }
        print("SYSTEM STATISTICS", statisticsDao.systemSummary());
    }

    private static void print(String title, Map<String, String> stats) {
        System.out.println("\n" + ConsoleUI.paint(ConsoleUI.BOLD + ConsoleUI.CYAN, title));
        stats.forEach((label, value) -> System.out.println("  " + ConsoleUI.pad(label, 38) + " : "
                + ConsoleUI.paint(ConsoleUI.BOLD + ConsoleUI.YELLOW, value)));
    }
}
