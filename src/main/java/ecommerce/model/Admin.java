package ecommerce.model;

/** Administrator: all customer operations plus seller approval and system statistics. */
public class Admin extends Customer {
    /** Creates a new {@code Admin}. */
    public Admin() { }

    @Override public Role getRole() { return Role.ADMIN; }
    @Override public boolean isAdmin() { return true; }
}
