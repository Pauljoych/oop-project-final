package ecommerce.dao;

import ecommerce.model.Product;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Tables {@code products} and {@code ratings}. OWNER: Person 2
 * ({@link #decreaseStock}: Person 3, {@link #rate}, {@link #findPurchasedBy}: Person 4).
 */
public class ProductDao {
    /** Creates a new {@code ProductDao}. */
    public ProductDao() { }


    /** Sort options mapped to SAFE column names (user text never goes into ORDER BY). */
    public enum SortField {
        /** By name. */ NAME("p.name"),
        /** By price. */ PRICE("p.price"),
        /** By average rating. */ RATING("p.avg_rating");

        private final String column;
        SortField(String column) { this.column = column; }
        /** @return SQL column */ public String getColumn() { return column; }
    }

    /** Base SELECT with seller name; append WHERE / ORDER BY. */
    static final String BASE_SELECT = "SELECT p.*, CONCAT(u.name, ' ', u.surname) AS seller_name "
            + "FROM products p JOIN users u ON u.user_id = p.seller_id ";

    /**
     * @param productId id
     * @return active product or null
     */
    public Product findById(int productId) {
        return Database.queryOne(BASE_SELECT + "WHERE p.product_id = ? AND p.is_active = TRUE",
                ProductDao::mapRow, productId);
    }

    /**
     * Search by name and sort, in one query.
     *
     * @param keyword   part of the name ("" = all)
     * @param sort      sort column
     * @param ascending ASC or DESC
     * @return active products
     */
    public List<Product> search(String keyword, SortField sort, boolean ascending) {
        String sql = BASE_SELECT + "WHERE p.is_active = TRUE AND p.name LIKE ? "
                + "ORDER BY " + sort.getColumn() + (ascending ? " ASC" : " DESC") + ", p.product_id";
        return Database.query(sql, ProductDao::mapRow, "%" + keyword + "%");
    }

    /**
     * @param sellerId seller
     * @return the seller's active products
     */
    public List<Product> findBySeller(int sellerId) {
        return Database.query(BASE_SELECT + "WHERE p.seller_id = ? AND p.is_active = TRUE ORDER BY p.product_id",
                ProductDao::mapRow, sellerId);
    }

    /** @return every product incl. deleted ones (admin view) */
    public List<Product> findAll() {
        return Database.query(BASE_SELECT + "ORDER BY p.product_id", ProductDao::mapRow);
    }

    /**
     * @param userId customer
     * @return products the customer has bought (for rating)
     */
    public List<Product> findPurchasedBy(int userId) {
        return Database.query(BASE_SELECT + "WHERE p.product_id IN (SELECT oi.product_id FROM order_items oi "
                + "JOIN orders o ON o.order_id = oi.order_id WHERE o.customer_id = ?) ORDER BY p.name",
                ProductDao::mapRow, userId);
    }

    /** @param p new product (sellerId set); sets its generated id */
    public void insert(Product p) {
        int id = Database.insert("INSERT INTO products (seller_id, category_id, name, price, item_condition, vat_rate, "
                + "stock_quantity) VALUES (?, ?, ?, ?, ?, ?, ?)", p.getSellerId(), p.getCategory().getId(),
                p.getName(), p.getPrice(), p.getCondition(), p.getVatRate(), p.getStockQuantity());
        p.setProductId(id);
    }

    /**
     * Ownership check is in the SQL ({@code AND seller_id = ?}).
     *
     * @param p        product with new values
     * @param sellerId logged-in seller
     * @return false if no row changed (not found or not the owner)
     */
    public boolean update(Product p, int sellerId) {
        return Database.update("UPDATE products SET name = ?, price = ?, item_condition = ?, vat_rate = ?, "
                + "stock_quantity = ? WHERE product_id = ? AND seller_id = ? AND is_active = TRUE",
                p.getName(), p.getPrice(), p.getCondition(), p.getVatRate(), p.getStockQuantity(),
                p.getProductId(), sellerId) == 1;
    }

    /**
     * Soft delete (is_active = FALSE) because old orders still reference the row.
     *
     * @param productId product
     * @param sellerId  logged-in seller (must own it)
     * @return false if not found or not the owner
     */
    public boolean delete(int productId, int sellerId) {
        boolean deleted = Database.update("UPDATE products SET is_active = FALSE "
                + "WHERE product_id = ? AND seller_id = ? AND is_active = TRUE", productId, sellerId) == 1;
        if (deleted) { Database.update("DELETE FROM cart_items WHERE product_id = ?", productId); }
        return deleted;
    }

    /**
     * Decreases stock inside the checkout transaction; never goes below 0.
     *
     * @param c         connection of the transaction
     * @param productId product
     * @param qty       quantity bought
     * @return false if stock was not enough
     * @throws SQLException on DB error
     */
    public boolean decreaseStock(Connection c, int productId, int qty) throws SQLException {
        return Database.update(c, "UPDATE products SET stock_quantity = stock_quantity - ? "
                + "WHERE product_id = ? AND is_active = TRUE AND stock_quantity >= ?", qty, productId, qty) == 1;
    }

    /**
     * Saves a 1-5 rating (one per user per product, re-rating replaces it) and recalculates the average.
     *
     * @param userId    rater (caller checks {@link OrderDao#hasPurchased})
     * @param productId product
     * @param score     1..5
     */
    public void rate(int userId, int productId, int score) {
        Database.update("INSERT INTO ratings (user_id, product_id, score) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE score = ?", userId, productId, score, score);
        Database.update("UPDATE products SET avg_rating = (SELECT IFNULL(AVG(score), 0) FROM ratings WHERE product_id = ?), "
                + "rating_count = (SELECT COUNT(*) FROM ratings WHERE product_id = ?) WHERE product_id = ?",
                productId, productId, productId);
    }

    /**
     * @param rs row from {@link #BASE_SELECT}
     * @return product of the right subclass
     * @throws SQLException on column error
     */
    static Product mapRow(ResultSet rs) throws SQLException {
        Product p = Product.create(Product.Category.fromId(rs.getInt("category_id")));
        p.setProductId(rs.getInt("product_id"));
        p.setSellerId(rs.getInt("seller_id"));
        p.setSellerName(rs.getString("seller_name"));
        p.setName(rs.getString("name"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setCondition(Product.Condition.valueOf(rs.getString("item_condition")));
        p.setVatRate(rs.getBigDecimal("vat_rate"));
        p.setStockQuantity(rs.getInt("stock_quantity"));
        p.setAvgRating(rs.getBigDecimal("avg_rating"));
        p.setRatingCount(rs.getInt("rating_count"));
        p.setActive(rs.getBoolean("is_active"));
        return p;
    }
}
