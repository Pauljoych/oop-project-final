package ecommerce.model;

/** A Customer whose seller application was approved: can buy AND sell. */
public class Seller extends Customer {
    /** Creates a new {@code Seller}. */
    public Seller() { }

    @Override public Role getRole() { return Role.SELLER; }
    @Override public boolean canSell() { return true; }
}
