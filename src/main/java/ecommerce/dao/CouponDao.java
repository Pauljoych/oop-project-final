package ecommerce.dao;

import ecommerce.model.Coupon;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/** Table {@code coupons}. OWNER: Person 3. */
public class CouponDao {
    /** Creates a new {@code CouponDao}. */
    public CouponDao() { }


    /** @param coupon new coupon (sets its id) */
    public void insert(Coupon coupon) {
        int id = Database.insert("INSERT INTO coupons (code, user_id, discount_type, discount_value) VALUES (?, ?, ?, ?)",
                coupon.getCode(), coupon.getUserId(), coupon.getType(), coupon.getDiscountValue());
        coupon.setCouponId(id);
    }

    /**
     * @param userId owner
     * @return unused coupons
     */
    public List<Coupon> findUnused(int userId) {
        return Database.query("SELECT * FROM coupons WHERE user_id = ? AND is_used = FALSE ORDER BY coupon_id",
                CouponDao::mapRow, userId);
    }

    /**
     * @param c        connection of the checkout transaction
     * @param couponId coupon
     * @return false if the coupon was already used
     * @throws SQLException on DB error
     */
    public boolean markUsed(Connection c, int couponId) throws SQLException {
        return Database.update(c, "UPDATE coupons SET is_used = TRUE WHERE coupon_id = ? AND is_used = FALSE", couponId) == 1;
    }

    private static Coupon mapRow(ResultSet rs) throws SQLException {
        Coupon c = Coupon.create(rs.getString("discount_type"));
        c.setCouponId(rs.getInt("coupon_id"));
        c.setCode(rs.getString("code"));
        c.setUserId(rs.getInt("user_id"));
        c.setDiscountValue(rs.getBigDecimal("discount_value"));
        c.setUsed(rs.getBoolean("is_used"));
        return c;
    }
}
