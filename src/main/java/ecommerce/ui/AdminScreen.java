package ecommerce.ui;

import ecommerce.AppException;
import ecommerce.dao.ActionHistoryDao;
import ecommerce.dao.ProductDao;
import ecommerce.dao.UserDao;
import ecommerce.model.ActionRecord;
import ecommerce.model.User;

import java.time.format.DateTimeFormatter;
import java.util.List;

/** Seller applications, read-only views of users/products, undo of own decisions. OWNER: Person 4. */
public class AdminScreen {
    private final User admin;
    private final UserDao userDao = new UserDao();
    private final ProductDao productDao = new ProductDao();
    private final ActionHistoryDao historyDao = new ActionHistoryDao();

    /** @param admin logged-in admin */
    public AdminScreen(User admin) { this.admin = admin; }

    /** Approve or reject PENDING seller applications. */
    public void sellerApplications() {
        requireAdmin();
        List<User> pending = userDao.findAll().stream()
                .filter(u -> u.getSellerStatus() == User.SellerStatus.PENDING).toList();
        if (pending.isEmpty()) { ConsoleUI.info("No pending seller applications."); return; }
        printUsers(pending);
        int id = InputHelper.readInt("User ID to decide (0 = back): ", 0, Integer.MAX_VALUE);
        if (id == 0) { return; }
        User applicant = pending.stream().filter(u -> u.getUserId() == id).findFirst()
                .orElseThrow(() -> new AppException("User #" + id + " has no pending application."));
        int d = InputHelper.readInt("[1] Approve  [2] Reject  [0] Back: ", 0, 2);
        if (d == 0) { return; }
        boolean approve = d == 1;
        userDao.updateRoleAndStatus(id, approve ? User.Role.SELLER : User.Role.CUSTOMER,
                approve ? User.SellerStatus.APPROVED : User.SellerStatus.REJECTED);
        historyDao.insert(new ActionRecord(0, admin.getUserId(),
                approve ? ActionRecord.Type.SELLER_APPROVE : ActionRecord.Type.SELLER_REJECT,
                id, null, "PENDING", approve ? "APPROVED" : "REJECTED"));
        ConsoleUI.success(applicant.getFullName() + (approve ? " is now a seller." : "'s application was rejected."));
    }

    /** Table of all users (password hashes are never shown). */
    public void viewUsers() {
        requireAdmin();
        printUsers(userDao.findAll());
    }

    /** Table of all products, including deleted ones. */
    public void viewProducts() {
        requireAdmin();
        ProductScreen.printTable(productDao.findAll());
    }

    /** Undo own approve/reject decisions after confirmation. */
    public void undoActions() {
        requireAdmin();
        List<ActionRecord> actions = historyDao.findUndoable(admin.getUserId(),
                ActionRecord.Type.SELLER_APPROVE, ActionRecord.Type.SELLER_REJECT);
        if (actions.isEmpty()) { ConsoleUI.info("Nothing to undo."); return; }
        for (int i = 0; i < actions.size(); i++) { ConsoleUI.option(i + 1, actions.get(i).describe()); }
        int choice = InputHelper.readInt("Action to undo (0 = back): ", 0, actions.size());
        if (choice == 0) { return; }
        ActionRecord r = actions.get(choice - 1);
        if (!InputHelper.confirm("Revert " + r.describe() + "? The application becomes PENDING again")) {
            ConsoleUI.info("Cancelled.");
            return;
        }
        historyDao.undo(r);
        ConsoleUI.success("Reverted.");
    }

    private static void printUsers(List<User> users) {
        DateTimeFormatter date = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        String fmt = "%-4s %-16s %-26s %-28s %-9s %-9s %-10s%n";
        System.out.print(ConsoleUI.BOLD + ConsoleUI.CYAN);
        System.out.printf(fmt, "ID", "Username", "Name", "E-mail", "Role", "Seller", "Joined");
        System.out.print(ConsoleUI.RESET);
        for (User u : users) {
            System.out.printf(fmt, u.getUserId(), ConsoleUI.pad(u.getUsername(), 16), ConsoleUI.pad(u.getFullName(), 26),
                    ConsoleUI.pad(u.getEmail(), 28), u.getRole(), u.getSellerStatus(),
                    u.getCreatedAt() == null ? "" : u.getCreatedAt().format(date));
        }
    }

    private void requireAdmin() {
        if (!admin.isAdmin()) { throw new AppException("Only admins can do this."); }
    }
}
