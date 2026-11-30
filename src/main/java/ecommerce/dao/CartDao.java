package ecommerce.dao;

import ecommerce.model.Cart;

import java.sql.Connection;
import java.sql.SQLException;

/** Table {@code cart_items}. OWNER: Person 3. */
public class CartDao {
    /** Creates a new {@code CartDao}. */
    public CartDao() { }


    /**
     * @param userId owner
     * @return cart with full (active) products
     */
    public Cart findCart(int userId) {
        Cart cart = new Cart();
        Database.query(ProductDao.BASE_SELECT.replace("SELECT p.*", "SELECT p.*, ci.quantity AS cart_qty")
                        + "JOIN cart_items ci ON ci.product_id = p.product_id "
                        + "WHERE ci.user_id = ? AND p.is_active = TRUE ORDER BY p.name",
                rs -> new Cart.Item(ProductDao.mapRow(rs), rs.getInt("cart_qty")), userId)
                .forEach(cart::add);
        return cart;
    }

    /**
     * @param userId    owner
     * @param productId product
     * @return quantity already in the cart (0 if none)
     */
    public int quantityOf(int userId, int productId) {
        Integer q = Database.queryOne("SELECT quantity FROM cart_items WHERE user_id = ? AND product_id = ?",
                rs -> rs.getInt(1), userId, productId);
        return q == null ? 0 : q;
    }

    /**
     * Adds a product or increases its quantity.
     *
     * @param userId    owner
     * @param productId product
     * @param qty       quantity to add (&gt; 0)
     */
    public void add(int userId, int productId, int qty) {
        Database.update("INSERT INTO cart_items (user_id, product_id, quantity) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE quantity = quantity + ?", userId, productId, qty, qty);
    }

    /**
     * @param userId    owner
     * @param productId product
     * @param qty       new quantity (&gt; 0)
     */
    public void setQuantity(int userId, int productId, int qty) {
        Database.update("UPDATE cart_items SET quantity = ? WHERE user_id = ? AND product_id = ?", qty, userId, productId);
    }

    /**
     * @param userId    owner
     * @param productId product to remove
     */
    public void remove(int userId, int productId) {
        Database.update("DELETE FROM cart_items WHERE user_id = ? AND product_id = ?", userId, productId);
    }

    /**
     * Empties the cart inside the checkout transaction.
     *
     * @param c      connection of the transaction
     * @param userId owner
     * @throws SQLException on DB error
     */
    public void clear(Connection c, int userId) throws SQLException {
        Database.update(c, "DELETE FROM cart_items WHERE user_id = ?", userId);
    }
}
