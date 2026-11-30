package ecommerce.ui;

import ecommerce.model.User;

import java.util.List;

/** Admin menu = all customer items + admin items (INHERITANCE). */
public class AdminMenu extends CustomerMenu {
    private final AdminScreen adminScreen;
    private final StatisticsScreen statisticsScreen;

    /** @param user logged-in admin */
    public AdminMenu(User user) {
        super(user);
        adminScreen = new AdminScreen(user);
        statisticsScreen = new StatisticsScreen(user);
    }

    @Override protected String getTitle() { return "ADMIN MENU"; }

    @Override
    protected List<Item> buildItems() {
        List<Item> items = super.buildItems();
        items.add(new Item("[Admin] Seller applications", adminScreen::sellerApplications)); // P4
        items.add(new Item("[Admin] View all users", adminScreen::viewUsers));               // P4
        items.add(new Item("[Admin] View all products", adminScreen::viewProducts));         // P4
        items.add(new Item("[Admin] Undo my actions", adminScreen::undoActions));            // P4
        items.add(new Item("[Admin] System statistics", statisticsScreen::systemStats));     // P4
        return items;
    }
}
