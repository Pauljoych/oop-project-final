package ecommerce.ui;

import ecommerce.AppException;
import ecommerce.model.User;

import java.util.List;

/**
 * Abstract menu (TEMPLATE METHOD): {@link #show()} is fixed; subclasses give a title and items.
 * Every action runs in {@link #runSafely}, so the application never crashes from a menu.
 */
public abstract class Menu {
    /**
     * One numbered menu line.
     *
     * @param label  text shown
     * @param action what happens when chosen
     */
    public record Item(String label, Runnable action) { }

    /** Logged-in user (null on the login menu until somebody logs in). */
    protected User user;

    /** @param user logged-in user or null */
    protected Menu(User user) { this.user = user; }

    /** @return header title */
    protected abstract String getTitle();

    /** @return entries, numbered from 1 */
    protected abstract List<Item> buildItems();

    /** @return label of option 0 */
    protected String getExitLabel() { return "Logout"; }

    /** @return true to leave the menu automatically */
    protected boolean shouldClose() { return false; }

    /**
     * @param user logged-in user
     * @return the main menu for the user's role
     */
    public static Menu forUser(User user) {
        if (user.isAdmin()) { return new AdminMenu(user); }
        if (user.canSell()) { return new SellerMenu(user); }
        return new CustomerMenu(user);
    }

    /** Shows the menu until the user picks 0 or {@link #shouldClose()} is true. */
    public void show() {
        while (!shouldClose()) {
            ConsoleUI.clear();
            ConsoleUI.header(getTitle(), user);
            List<Item> items = buildItems();
            for (int i = 0; i < items.size(); i++) { ConsoleUI.option(i + 1, items.get(i).label()); }
            ConsoleUI.option(0, getExitLabel());
            int choice = InputHelper.readInt("\nYour choice: ", 0, items.size());
            if (choice == 0) { return; }
            runSafely(items.get(choice - 1).action());
        }
    }

    /**
     * Runs an action and turns every exception into a message.
     *
     * @param action action
     */
    private static void runSafely(Runnable action) {
        try {
            action.run();
        } catch (AppException e) {
            ConsoleUI.error(e.getMessage());
        } catch (RuntimeException e) {
            ConsoleUI.error("Unexpected error: " + e.getMessage());
        }
        InputHelper.pause();
    }
}
