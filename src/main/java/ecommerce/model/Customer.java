package ecommerce.model;

/** A regular buyer. Every newly registered user is a Customer. */
public class Customer extends User {
    /** Creates a new {@code Customer}. */
    public Customer() { }

    @Override public Role getRole() { return Role.CUSTOMER; }
}
