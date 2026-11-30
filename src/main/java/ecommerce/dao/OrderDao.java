package ecommerce.dao;

import ecommerce.AppException;
import ecommerce.model.Cart;
import ecommerce.model.Coupon;
import ecommerce.model.Order;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tables {@code orders} and {@code order_items}. OWNER: Person 3
 * ({@link #findSalesBySeller}: Person 2, {@link #hasPurchased}: Person 4).
 */
public class OrderDao {
    /** Creates a new {@code OrderDao}. */
    public OrderDao() { }

    private final ProductDao productDao = new ProductDao();
    private final CartDao cartDao = new CartDao();
    private final CouponDao couponDao = new CouponDao();

    /**
     * Checkout as ONE transaction: decrease stock, save order + items, use coupon, empty cart.
     * If anything fails (e.g. not enough stock) everything is rolled back.
     *
     * @param userId buyer
     * @param cart   cart
     * @param coupon coupon or null
     * @return the created order (it gives one wheel spin)
     */
    public Order checkout(int userId, Cart cart, Coupon coupon) {
        if (cart.isEmpty()) { throw new AppException("Your cart is empty."); }
        Order order = new Order();
        order.setCustomerId(userId);
        order.setSubtotal(cart.subtotal());
        order.setVatTotal(cart.vatTotal());
        order.setDiscount(cart.discount(coupon));
        order.setShippingFee(cart.shipping(coupon));
        order.setTotal(cart.total(coupon));
        order.setCouponId(coupon == null ? null : coupon.getCouponId());

        try (Connection c = Database.getConnection()) {
            c.setAutoCommit(false);
            try {
                for (Cart.Item i : cart.getItems()) {
                    if (!productDao.decreaseStock(c, i.product().getProductId(), i.quantity())) {
                        throw new AppException("Not enough stock for '" + i.product().getName()
                                + "'. Nothing was charged - please change the quantity.");
                    }
                }
                int orderId = Database.insert(c, "INSERT INTO orders (customer_id, subtotal, vat_total, shipping_fee, "
                        + "discount_amount, total_amount, coupon_id) VALUES (?, ?, ?, ?, ?, ?, ?)",
                        userId, order.getSubtotal(), order.getVatTotal(), order.getShippingFee(),
                        order.getDiscount(), order.getTotal(), order.getCouponId());
                order.setOrderId(orderId);
                for (Cart.Item i : cart.getItems()) {
                    Order.Item line = new Order.Item(orderId, i.product().getProductId(), i.product().getSellerId(),
                            i.product().getName(), i.product().getPrice(), i.product().getVatRate(),
                            i.quantity(), Cart.lineTotal(i));
                    Database.update(c, "INSERT INTO order_items (order_id, product_id, seller_id, product_name, "
                            + "unit_price, vat_rate, quantity, line_total) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                            orderId, line.productId(), line.sellerId(), line.productName(), line.unitPrice(),
                            line.vatRate(), line.quantity(), line.lineTotal());
                    order.getItems().add(line);
                }
                if (coupon != null && !couponDao.markUsed(c, coupon.getCouponId())) {
                    throw new AppException("This coupon was already used.");
                }
                cartDao.clear(c, userId);
                c.commit();
                return order;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new AppException("Checkout failed, nothing was charged: " + e.getMessage(), e);
        }
    }

    /**
     * @param customerId customer
     * @return orders with items, newest first
     */
    public List<Order> findByCustomer(int customerId) {
        Map<Integer, Order> orders = new LinkedHashMap<>();
        Database.query("SELECT * FROM orders WHERE customer_id = ? ORDER BY order_id DESC",
                OrderDao::mapOrder, customerId).forEach(o -> orders.put(o.getOrderId(), o));
        Database.query("SELECT oi.* FROM order_items oi JOIN orders o ON o.order_id = oi.order_id "
                + "WHERE o.customer_id = ? ORDER BY oi.order_item_id", OrderDao::mapItem, customerId)
                .forEach(i -> orders.get(i.orderId()).getItems().add(i));
        return List.copyOf(orders.values());
    }

    /**
     * @param customerId customer
     * @return number of orders whose wheel spin is not used yet
     */
    public int countSpins(int customerId) {
        return Integer.parseInt(Database.queryValue(
                "SELECT COUNT(*) FROM orders WHERE customer_id = ? AND coupon_spin_used = FALSE", customerId));
    }

    /**
     * Each order gives one spin; uses the spin of the oldest order that still has one.
     *
     * @param customerId customer
     * @return true if a spin was available (and is now used)
     */
    public boolean useSpin(int customerId) {
        return Database.update("UPDATE orders SET coupon_spin_used = TRUE "
                + "WHERE customer_id = ? AND coupon_spin_used = FALSE ORDER BY order_id LIMIT 1", customerId) == 1;
    }

    /**
     * @param sellerId seller
     * @return sold lines of the seller's products, newest first
     */
    public List<Order.Item> findSalesBySeller(int sellerId) {
        return Database.query("SELECT * FROM order_items WHERE seller_id = ? ORDER BY order_item_id DESC",
                OrderDao::mapItem, sellerId);
    }

    /**
     * Rule: only buyers can rate.
     *
     * @param userId    user
     * @param productId product
     * @return true if the user has an order containing the product
     */
    public boolean hasPurchased(int userId, int productId) {
        return Database.queryOne("SELECT 1 FROM order_items oi JOIN orders o ON o.order_id = oi.order_id "
                + "WHERE o.customer_id = ? AND oi.product_id = ? LIMIT 1", rs -> 1, userId, productId) != null;
    }

    private static Order mapOrder(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId(rs.getInt("order_id"));
        o.setCustomerId(rs.getInt("customer_id"));
        o.setSubtotal(rs.getBigDecimal("subtotal"));
        o.setVatTotal(rs.getBigDecimal("vat_total"));
        o.setShippingFee(rs.getBigDecimal("shipping_fee"));
        o.setDiscount(rs.getBigDecimal("discount_amount"));
        o.setTotal(rs.getBigDecimal("total_amount"));
        int couponId = rs.getInt("coupon_id");
        o.setCouponId(rs.wasNull() ? null : couponId);
        o.setSpinUsed(rs.getBoolean("coupon_spin_used"));
        Timestamp t = rs.getTimestamp("created_at");
        if (t != null) { o.setCreatedAt(t.toLocalDateTime()); }
        return o;
    }

    private static Order.Item mapItem(ResultSet rs) throws SQLException {
        return new Order.Item(rs.getInt("order_id"), rs.getInt("product_id"), rs.getInt("seller_id"),
                rs.getString("product_name"), rs.getBigDecimal("unit_price"), rs.getBigDecimal("vat_rate"),
                rs.getInt("quantity"), rs.getBigDecimal("line_total"));
    }
}
