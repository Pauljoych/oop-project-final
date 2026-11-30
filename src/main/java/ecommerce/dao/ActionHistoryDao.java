package ecommerce.dao;

import ecommerce.model.ActionRecord;
import ecommerce.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

/** Table {@code action_history}: records changes so they can be UNDONE. OWNER: Person 1 (seller part: Person 4). */
public class ActionHistoryDao {
    /** Creates a new {@code ActionHistoryDao}. */
    public ActionHistoryDao() { }

    private final UserDao userDao = new UserDao();

    /** @param r action to save (its actionId is ignored) */
    public void insert(ActionRecord r) {
        Database.insert("INSERT INTO action_history (actor_id, action_type, target_id, field_name, old_value, new_value) "
                + "VALUES (?, ?, ?, ?, ?, ?)", r.actorId(), r.type(), r.targetId(), r.fieldName(), r.oldValue(), r.newValue());
    }

    /**
     * @param actorId user who did the actions
     * @param types   types to include
     * @return actions not undone yet, newest first
     */
    public List<ActionRecord> findUndoable(int actorId, ActionRecord.Type... types) {
        String marks = String.join(", ", Collections.nCopies(types.length, "?"));   // one ? per type
        Object[] params = new Object[types.length + 1];
        params[0] = actorId;
        System.arraycopy(types, 0, params, 1, types.length);
        return Database.query("SELECT * FROM action_history WHERE actor_id = ? AND is_undone = FALSE "
                + "AND action_type IN (" + marks + ") ORDER BY action_id DESC", ActionHistoryDao::mapRow, params);
    }

    /**
     * Reverts an action and marks it undone.
     * ACCOUNT_CHANGE: the field gets its old value back.
     * SELLER_APPROVE / SELLER_REJECT: the applicant becomes a CUSTOMER with a PENDING application again.
     *
     * @param r action to revert
     */
    public void undo(ActionRecord r) {
        if (r.type() == ActionRecord.Type.ACCOUNT_CHANGE) {
            userDao.updateField(r.actorId(), r.fieldName(), r.oldValue());
        } else {
            userDao.updateRoleAndStatus(r.targetId(), User.Role.CUSTOMER, User.SellerStatus.PENDING);
        }
        Database.update("UPDATE action_history SET is_undone = TRUE WHERE action_id = ?", r.actionId());
    }

    private static ActionRecord mapRow(ResultSet rs) throws SQLException {
        int target = rs.getInt("target_id");
        Integer targetId = rs.wasNull() ? null : target;
        return new ActionRecord(rs.getInt("action_id"), rs.getInt("actor_id"),
                ActionRecord.Type.valueOf(rs.getString("action_type")), targetId,
                rs.getString("field_name"), rs.getString("old_value"), rs.getString("new_value"));
    }
}
