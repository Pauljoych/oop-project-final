package ecommerce.dao;

import ecommerce.AppException;
import ecommerce.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Set;

/** Table {@code users}. OWNER: Person 1 ({@link #updateRoleAndStatus}, {@link #findAll}: Person 4). */
public class UserDao {
    /** Creates a new {@code UserDao}. */
    public UserDao() { }


    /** Columns a user may change (whitelist: only these may be put into SQL text). */
    public static final Set<String> EDITABLE_COLUMNS = Set.of("name", "surname", "email", "password_hash");

    /**
     * @param username username
     * @return the user (correct subclass for its role) or null
     */
    public User findByUsername(String username) {
        return Database.queryOne("SELECT * FROM users WHERE username = ?", UserDao::mapRow, username);
    }

    /**
     * @param column "username" or "email"
     * @param value  value to look for
     * @return true if a user already uses it
     */
    public boolean isTaken(String column, String value) {
        if (!column.equals("username") && !column.equals("email")) { throw new AppException("Bad column: " + column); }
        return Database.queryOne("SELECT 1 FROM users WHERE " + column + " = ?", rs -> 1, value) != null;
    }

    /**
     * Inserts a new CUSTOMER and sets its generated id.
     *
     * @param user user with password hash already set
     */
    public void insert(User user) {
        int id = Database.insert("INSERT INTO users (username, password_hash, name, surname, email, role, seller_status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)", user.getUsername(), user.getPasswordHash(), user.getName(),
                user.getSurname(), user.getEmail(), user.getRole(), user.getSellerStatus());
        user.setUserId(id);
    }

    /**
     * @param userId user
     * @param column one of {@link #EDITABLE_COLUMNS}
     * @param value  new value
     */
    public void updateField(int userId, String column, String value) {
        if (!EDITABLE_COLUMNS.contains(column)) { throw new AppException("Column not editable: " + column); }
        Database.update("UPDATE users SET " + column + " = ? WHERE user_id = ?", value, userId);
    }

    /**
     * Used by: apply for seller, admin approve/reject, and their undo.
     *
     * @param userId user
     * @param role   new role
     * @param status new seller status
     */
    public void updateRoleAndStatus(int userId, User.Role role, User.SellerStatus status) {
        Database.update("UPDATE users SET role = ?, seller_status = ? WHERE user_id = ?", role, status, userId);
    }

    /** @return all users ordered by id */
    public List<User> findAll() {
        return Database.query("SELECT * FROM users ORDER BY user_id", UserDao::mapRow);
    }

    /**
     * @param rs row of {@code users}
     * @return user of the right subclass
     * @throws SQLException on column error
     */
    static User mapRow(ResultSet rs) throws SQLException {
        User u = User.create(User.Role.valueOf(rs.getString("role")));
        u.setUserId(rs.getInt("user_id"));
        u.setUsername(rs.getString("username"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setName(rs.getString("name"));
        u.setSurname(rs.getString("surname"));
        u.setEmail(rs.getString("email"));
        u.setSellerStatus(User.SellerStatus.valueOf(rs.getString("seller_status")));
        Timestamp t = rs.getTimestamp("created_at");
        if (t != null) { u.setCreatedAt(t.toLocalDateTime()); }
        return u;
    }
}
