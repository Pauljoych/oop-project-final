package ecommerce;

import ecommerce.dao.Database;
import ecommerce.model.User;
import ecommerce.ui.ConsoleUI;
import ecommerce.ui.LoginMenu;
import ecommerce.ui.Menu;

/**
 * Entry point: animation, DB check, then login -> role menu -> logout, until the user exits.
 *
 * @author Group XX
 */
public final class Main {
    private Main() { }

    /**
     * Starts the application.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        ConsoleUI.startupAnimation();
        String problem = Database.connectionProblem();
        if (problem != null) {
            ConsoleUI.error("Cannot connect to the database (" + Database.describe() + "): " + problem);
            ConsoleUI.info("Check that the server is running and the values in .env are correct.");
            return;
        }
        try {
            while (true) {
                LoginMenu login = new LoginMenu();
                login.show();
                User user = login.getUser();
                if (user == null) { break; }          // "Exit application"
                Menu.forUser(user).show();            // returns on "Logout"
            }
        } catch (RuntimeException e) {
            ConsoleUI.error("Fatal error: " + e.getMessage());
        } finally {
            ConsoleUI.shutdownAnimation();
        }
    }
}
