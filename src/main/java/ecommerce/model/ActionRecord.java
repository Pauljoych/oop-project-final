package ecommerce.model;

/**
 * One row of {@code action_history}, used for UNDO.
 *
 * @param actionId  id (0 before insert)
 * @param actorId   user who did the action
 * @param type      action type
 * @param targetId  affected user for seller decisions, else null
 * @param fieldName changed column for ACCOUNT_CHANGE, else null
 * @param oldValue  value before
 * @param newValue  value after
 */
public record ActionRecord(int actionId, int actorId, Type type, Integer targetId,
                           String fieldName, String oldValue, String newValue) {

    /** Kinds of actions (matches the DB enum). */
    public enum Type {
        /** User changed one of their own fields. */ ACCOUNT_CHANGE,
        /** Admin approved a seller application. */ SELLER_APPROVE,
        /** Admin rejected a seller application. */ SELLER_REJECT
    }

    /** @return one line shown before the user confirms the undo (never shows passwords) */
    public String describe() {
        if (type == Type.ACCOUNT_CHANGE) {
            return "password_hash".equals(fieldName) ? "Password change"
                    : "Change " + fieldName + ": '" + oldValue + "' -> '" + newValue + "'";
        }
        return type + " of user #" + targetId;
    }
}
