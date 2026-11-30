package ecommerce.ui;

import ecommerce.model.User;

import java.util.List;

/** First menu: login / register / exit. Closes as soon as somebody logs in. */
public class LoginMenu extends Menu {
    private final AuthScreen authScreen = new AuthScreen();

    /** Creates the login menu (nobody logged in yet). */
    public LoginMenu() { super(null); }

    /** @return the logged-in user, or null if the user chose "Exit" */
    public User getUser() { return user; }

    @Override protected String getTitle() { return "WELCOME - Terminal E-Commerce"; }
    @Override protected String getExitLabel() { return "Exit application"; }
    @Override protected boolean shouldClose() { return user != null; }

    @Override
    protected List<Item> buildItems() {
        return List.of(
                new Item("Login", () -> user = authScreen.login()),
                new Item("Register", authScreen::register));
    }
}
