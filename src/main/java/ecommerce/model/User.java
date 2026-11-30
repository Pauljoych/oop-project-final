package ecommerce.model;

import java.time.LocalDateTime;

/**
 * Abstract base of every account (ABSTRACTION + ENCAPSULATION).
 * Hierarchy: {@link Customer} -> {@link Seller}, {@link Customer} -> {@link Admin} (INHERITANCE).
 * Role behaviour comes from overridden methods (POLYMORPHISM).
 */
public abstract class User {
    /** Creates a new {@code User}. */
    protected User() { }

    /** Roles, stored as-is in {@code users.role}. */
    public enum Role {
        /** Buyer. */ CUSTOMER,
        /** Approved seller (can also buy). */ SELLER,
        /** Administrator (can also buy). */ ADMIN
    }

    /** Seller application state: NONE -> PENDING -> APPROVED / REJECTED. */
    public enum SellerStatus {
        /** Never applied. */ NONE,
        /** Waiting for an admin. */ PENDING,
        /** Approved by an admin. */ APPROVED,
        /** Rejected by an admin. */ REJECTED
    }

    private int userId;
    private String username;
    private String passwordHash;
    private String name;
    private String surname;
    private String email;
    private SellerStatus sellerStatus = SellerStatus.NONE;
    private LocalDateTime createdAt;

    /** @return role of the concrete type */
    public abstract Role getRole();

    /** @return true if the user may manage own products */
    public boolean canSell() { return false; }

    /** @return true if the user may manage seller applications */
    public boolean isAdmin() { return false; }

    /**
     * Creates the right subclass for a role (FACTORY).
     *
     * @param role role from the DB
     * @return empty user of the matching type
     */
    public static User create(Role role) {
        switch (role) {
            case ADMIN:  return new Admin();
            case SELLER: return new Seller();
            default:     return new Customer();
        }
    }

    /** @return "Name Surname", shown at the top of every menu */
    public String getFullName() { return name + " " + surname; }

    /** @return id */ public int getUserId() { return userId; }
    /** @param id id */ public void setUserId(int id) { this.userId = id; }
    /** @return username */ public String getUsername() { return username; }
    /** @param u username */ public void setUsername(String u) { this.username = u; }
    /** @return PBKDF2 hash */ public String getPasswordHash() { return passwordHash; }
    /** @param h PBKDF2 hash */ public void setPasswordHash(String h) { this.passwordHash = h; }
    /** @return first name */ public String getName() { return name; }
    /** @param n first name */ public void setName(String n) { this.name = n; }
    /** @return surname */ public String getSurname() { return surname; }
    /** @param s surname */ public void setSurname(String s) { this.surname = s; }
    /** @return email */ public String getEmail() { return email; }
    /** @param e email */ public void setEmail(String e) { this.email = e; }
    /** @return seller status */ public SellerStatus getSellerStatus() { return sellerStatus; }
    /** @param s seller status */ public void setSellerStatus(SellerStatus s) { this.sellerStatus = s; }
    /** @return creation time */ public LocalDateTime getCreatedAt() { return createdAt; }
    /** @param t creation time */ public void setCreatedAt(LocalDateTime t) { this.createdAt = t; }

    @Override
    public String toString() { return getRole() + "[" + username + ", " + getFullName() + "]"; }
}
