package ecommerce.ui;

import ecommerce.PasswordHasher;
import ecommerce.dao.UserDao;
import ecommerce.model.Customer;
import ecommerce.model.User;

/** Login and registration. OWNER: Person 1. */
public class AuthScreen {
    /** Creates a new {@code AuthScreen}. */
    public AuthScreen() { }

    private final UserDao userDao = new UserDao();

    /**
     * Asks for credentials until they are correct (0 = back).
     *
     * @return logged-in user, or null if the user went back
     */
    public User login() {
        while (true) {
            String username = InputHelper.readNonEmpty("Username (0 = back): ");
            if (username == null) { return null; }
            String password = InputHelper.readPassword("Password: ");
            User user = userDao.findByUsername(username);
            if (user != null && PasswordHasher.verify(password, user.getPasswordHash())) {
                ConsoleUI.success("Welcome, " + user.getFullName() + "!");
                return user;
            }
            ConsoleUI.error("Invalid username or password. Please try again.");
        }
    }

    /** Registration form; every new user is a CUSTOMER. Type 0 at any field to cancel. */
    public void register() {
        ConsoleUI.info("New account - type 0 at any field to cancel.");
        String username = readUnique("username", "Username (3-20 letters, digits or _): ",
                InputHelper.USERNAME, "Username must be 3-20 characters: letters, digits or _.");
        if (username == null) { return; }
        String password = readNewPassword();
        if (password == null) { return; }
        String name = InputHelper.readMatching("Name (e.g. Ayşe): ", InputHelper.NAME, NAME_ERROR);
        if (name == null) { return; }
        String surname = InputHelper.readMatching("Surname (e.g. Yılmaz): ", InputHelper.NAME, NAME_ERROR);
        if (surname == null) { return; }
        String email = readUnique("email", "E-mail (e.g. ayse@mail.com): ", InputHelper.EMAIL,
                "Invalid e-mail. Example: ayse@mail.com");
        if (email == null) { return; }

        User user = new Customer();
        user.setUsername(username);
        user.setPasswordHash(PasswordHasher.hash(password));
        user.setName(name);
        user.setSurname(surname);
        user.setEmail(email);
        userDao.insert(user);
        ConsoleUI.success("Account created! You can now log in as '" + username + "'.");
    }

    /** Error message for names. */
    static final String NAME_ERROR = "Use 2-60 letters (Turkish letters, space, ' and - allowed).";

    /**
     * Reads a username or e-mail that matches the format and is not used yet.
     *
     * @return value or null on back
     */
    private String readUnique(String column, String prompt, java.util.regex.Pattern format, String error) {
        while (true) {
            String value = InputHelper.readMatching(prompt, format, error);
            if (value == null || !userDao.isTaken(column, value)) { return value; }
            ConsoleUI.error("This " + column + " is already used. Please choose another one.");
        }
    }

    /**
     * Reads a new password twice (hidden when possible).
     *
     * @return password or null on back
     */
    static String readNewPassword() {
        while (true) {
            String pw = InputHelper.readPassword("Password (at least 4 characters, 0 = cancel): ");
            if (InputHelper.BACK.equals(pw)) { return null; }
            if (!InputHelper.PASSWORD.matcher(pw).matches()) {
                ConsoleUI.error("Password must be at least 4 characters.");
            } else if (!pw.equals(InputHelper.readPassword("Repeat password: "))) {
                ConsoleUI.error("Passwords do not match.");
            } else {
                return pw;
            }
        }
    }
}
