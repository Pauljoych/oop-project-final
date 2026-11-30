package ecommerce.ui;

import ecommerce.model.User;

import java.util.List;

/** Seller menu = all customer items + seller items (INHERITANCE). */
public class SellerMenu extends CustomerMenu {
    private final SellerScreen sellerScreen;
    private final StatisticsScreen statisticsScreen;

    /** @param user logged-in seller */
    public SellerMenu(User user) {
        super(user);
        sellerScreen = new SellerScreen(user);
        statisticsScreen = new StatisticsScreen(user);
    }

    @Override protected String getTitle() { return "SELLER MENU"; }

    @Override
    protected List<Item> buildItems() {
        List<Item> items = super.buildItems();
        items.add(new Item("[Seller] My products", sellerScreen::listOwnProducts));   // P2
        items.add(new Item("[Seller] Add product", sellerScreen::addProduct));        // P2
        items.add(new Item("[Seller] Update product", sellerScreen::updateProduct));  // P2
        items.add(new Item("[Seller] Delete product", sellerScreen::deleteProduct));  // P2
        items.add(new Item("[Seller] Sales history", sellerScreen::salesHistory));    // P2
        items.add(new Item("[Seller] My statistics", statisticsScreen::sellerStats)); // P4
        return items;
    }
}
