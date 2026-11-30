package ecommerce.dao;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Locale;

/** Aggregate queries (COUNT, SUM, AVG, GROUP BY) as "label -> value". OWNER: Person 4. */
public class StatisticsDao {
    /** Creates a new {@code StatisticsDao}. */
    public StatisticsDao() { }


    /**
     * @param sellerId seller
     * @return label -> value, in display order
     */
    public LinkedHashMap<String, String> sellerSummary(int sellerId) {
        LinkedHashMap<String, String> m = new LinkedHashMap<>();
        m.put("Active products", Database.queryValue(
                "SELECT COUNT(*) FROM products WHERE seller_id = ? AND is_active = TRUE", sellerId));
        m.put("Units in stock", Database.queryValue(
                "SELECT IFNULL(SUM(stock_quantity), 0) FROM products WHERE seller_id = ? AND is_active = TRUE", sellerId));
        m.put("Orders with my products", Database.queryValue(
                "SELECT COUNT(DISTINCT order_id) FROM order_items WHERE seller_id = ?", sellerId));
        m.put("Units sold", Database.queryValue(
                "SELECT IFNULL(SUM(quantity), 0) FROM order_items WHERE seller_id = ?", sellerId));
        m.put("Revenue (incl. VAT)", money("SELECT IFNULL(SUM(line_total), 0.00) FROM order_items WHERE seller_id = ?", sellerId));
        m.put("Best seller", Database.queryValue("SELECT IFNULL((SELECT CONCAT(product_name, ' (', SUM(quantity), ' sold)') "
                + "FROM order_items WHERE seller_id = ? GROUP BY product_id, product_name "
                + "ORDER BY SUM(quantity) DESC LIMIT 1), '-')", sellerId));
        m.put("Average rating of my rated products", Database.queryValue(
                "SELECT IFNULL(ROUND(AVG(avg_rating), 2), '-') FROM products WHERE seller_id = ? AND rating_count > 0", sellerId));
        return m;
    }

    /** Runs a money query and formats it like "1,234.50 TL". */
    private static String money(String sql, Object... params) {
        return String.format(Locale.US, "%,.2f TL", new BigDecimal(Database.queryValue(sql, params)));
    }

    /** @return label -> value, in display order */
    public LinkedHashMap<String, String> systemSummary() {
        LinkedHashMap<String, String> m = new LinkedHashMap<>();
        for (String role : new String[] {"CUSTOMER", "SELLER", "ADMIN"}) {
            m.put("Users - " + role, Database.queryValue("SELECT COUNT(*) FROM users WHERE role = ?", role));
        }
        m.put("Pending seller applications", Database.queryValue(
                "SELECT COUNT(*) FROM users WHERE seller_status = 'PENDING'"));
        Database.query("SELECT c.display_name, COUNT(p.product_id) FROM categories c LEFT JOIN products p "
                + "ON p.category_id = c.category_id AND p.is_active = TRUE GROUP BY c.category_id, c.display_name "
                + "ORDER BY c.category_id", rs -> m.put("Products - " + rs.getString(1), rs.getString(2)));
        m.put("Orders", Database.queryValue("SELECT COUNT(*) FROM orders"));
        m.put("Total revenue", money("SELECT IFNULL(SUM(total_amount), 0.00) FROM orders"));
        m.put("Average order value", money("SELECT IFNULL(ROUND(AVG(total_amount), 2), 0.00) FROM orders"));
        m.put("Coupons won / used", Database.queryValue("SELECT COUNT(*) FROM coupons") + " / "
                + Database.queryValue("SELECT COUNT(*) FROM coupons WHERE is_used = TRUE"));
        m.put("Ratings given", Database.queryValue("SELECT COUNT(*) FROM ratings"));
        return m;
    }
}
