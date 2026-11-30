package ecommerce.ui;

import ecommerce.AppException;
import ecommerce.PasswordHasher;
import ecommerce.dao.ActionHistoryDao;
import ecommerce.dao.UserDao;
import ecommerce.model.ActionRecord;
import ecommerce.model.User;

import java.util.List;

/** Account settings, undo of own changes, seller application. OWNER: Person 1. */
public class AccountScreen {
    private final User user;
    private final UserDao userDao = new UserDao();
    private final ActionHistoryDao historyDao = new ActionHistoryDao();

    /** @param user logged-in user */
    public AccountScreen(User user) { this.user = user; }

    /** Shows the profile and changes one field (every change can be undone later). */
    public void settings() {
        System.out.println();
        System.out.println("  Username : " + user.getUsername());
        System.out.println("  Name     : " + user.getFullName());
        System.out.println("  E-mail   : " + user.getEmail());
        System.out.println("  Role     : " + user.getRole() + "   (seller application: " + user.getSellerStatus() + ")");
        System.out.println();
        ConsoleUI.option(1, "Change name");
        ConsoleUI.option(2, "Change surname");
        ConsoleUI.option(3, "Change e-mail");
        ConsoleUI.option(4, "Change password");
        ConsoleUI.option(0, "Back");
        switch (InputHelper.readInt("Your choice: ", 0, 4)) {
            case 1 -> change("name", InputHelper.readMatching("New name (0 = back): ", InputHelper.NAME, AuthScreen.NAME_ERROR));
            case 2 -> change("surname", InputHelper.readMatching("New surname (0 = back): ", InputHelper.NAME, AuthScreen.NAME_ERROR));
            case 3 -> changeEmail();
            case 4 -> changePassword();
            default -> { }
        }
    }

    private void changeEmail() {
        String email = InputHelper.readMatching("New e-mail (e.g. ayse@mail.com, 0 = back): ", InputHelper.EMAIL,
                "Invalid e-mail. Example: ayse@mail.com");
        if (email != null && !email.equals(user.getEmail()) && userDao.isTaken("email", email)) {
            throw new AppException("This e-mail is already used.");
        }
        change("email", email);
    }

    private void changePassword() {
        if (!PasswordHasher.verify(InputHelper.readPassword("Current password: "), user.getPasswordHash())) {
            throw new AppException("Current password is wrong.");
        }
        String pw = AuthScreen.readNewPassword();
        if (pw != null) { change("password_hash", PasswordHasher.hash(pw)); }
    }

    /** Saves the change, records it for undo and updates the logged-in user object. */
    private void change(String column, String newValue) {
        if (newValue == null) { return; }
        String oldValue = valueOf(column);
        userDao.updateField(user.getUserId(), column, newValue);
        historyDao.insert(new ActionRecord(0, user.getUserId(), ActionRecord.Type.ACCOUNT_CHANGE,
                null, column, oldValue, newValue));
        apply(column, newValue);
        ConsoleUI.success("Saved. (You can undo this from \"Undo account changes\".)");
    }

    /** Lists own changes; the chosen one is reverted only after confirmation. */
    public void undoChanges() {
        List<ActionRecord> actions = historyDao.findUndoable(user.getUserId(), ActionRecord.Type.ACCOUNT_CHANGE);
        if (actions.isEmpty()) { ConsoleUI.info("Nothing to undo."); return; }
        for (int i = 0; i < actions.size(); i++) { ConsoleUI.option(i + 1, actions.get(i).describe()); }
        int choice = InputHelper.readInt("Change to undo (0 = back): ", 0, actions.size());
        if (choice == 0) { return; }
        ActionRecord r = actions.get(choice - 1);
        if (!InputHelper.confirm("Revert: " + r.describe() + "?")) { ConsoleUI.info("Cancelled."); return; }
        historyDao.undo(r);
        apply(r.fieldName(), r.oldValue());
        ConsoleUI.success("Reverted.");
    }

    /** Sends a seller application; an admin must approve it. */
    public void applyForSeller() {
        if (user.getSellerStatus() == User.SellerStatus.PENDING) {
            throw new AppException("Your application is already waiting for admin approval.");
        }
        if (!InputHelper.confirm("Apply to become a seller?")) { return; }
        userDao.updateRoleAndStatus(user.getUserId(), User.Role.CUSTOMER, User.SellerStatus.PENDING);
        user.setSellerStatus(User.SellerStatus.PENDING);
        ConsoleUI.success("Application sent. After an admin approves it, log in again to see the seller menu.");
    }

    private String valueOf(String column) {
        return switch (column) {
            case "name" -> user.getName();
            case "surname" -> user.getSurname();
            case "email" -> user.getEmail();
            default -> user.getPasswordHash();
        };
    }

    private void apply(String column, String value) {
        switch (column) {
            case "name" -> user.setName(value);
            case "surname" -> user.setSurname(value);
            case "email" -> user.setEmail(value);
            default -> user.setPasswordHash(value);
        }
    }
}
