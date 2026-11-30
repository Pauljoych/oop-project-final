package ecommerce.ui;

import ecommerce.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Customer main menu. {@link SellerMenu} and {@link AdminMenu} EXTEND it
 * (INHERITANCE: Seller and Admin can do everything a Customer can).
 */
public class CustomerMenu extends Menu {
    private final ProductScreen productScreen;
    private final CartScreen cartScreen;
    private final OrderScreen orderScreen;
    private final RatingScreen ratingScreen;
    private final AccountScreen accountScreen;

    /** @param user logged-in user */
    public CustomerMenu(User user) {
        super(user);
        productScreen = new ProductScreen(user);
        cartScreen = new CartScreen(user);
        orderScreen = new OrderScreen(user);
        ratingScreen = new RatingScreen(user);
        accountScreen = new AccountScreen(user);
    }

    @Override protected String getTitle() { return "CUSTOMER MENU"; }

    @Override
    protected List<Item> buildItems() {
        List<Item> items = new ArrayList<>();
        items.add(new Item("Browse / search / sort products", productScreen::browse));   // P2
        items.add(new Item("My cart & checkout", cartScreen::show));                     // P3
        items.add(new Item("Spin the wheel (win coupons)", orderScreen::spinWheel));     // P3
        items.add(new Item("My coupons", orderScreen::showCoupons));                     // P3
        items.add(new Item("My purchase history", orderScreen::purchaseHistory));        // P3
        items.add(new Item("Rate a purchased product", ratingScreen::rate));             // P4
        items.add(new Item("Account settings", accountScreen::settings));                // P1
        items.add(new Item("Undo account changes", accountScreen::undoChanges));         // P1
        if (!user.canSell() && !user.isAdmin()) {
            items.add(new Item("Apply to become a Seller", accountScreen::applyForSeller)); // P1
        }
        return items;
    }
}
