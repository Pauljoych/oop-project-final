package ecommerce.model;

import java.math.BigDecimal;

/**
 * Abstract discount coupon (POLYMORPHISM via {@link #calculateDiscount}).
 * Subclasses: {@link PercentageCoupon}, {@link FixedAmountCoupon}.
 */
public abstract class Coupon {
    /** Creates a new {@code Coupon}. */
    protected Coupon() { }

    private int couponId;
    private String code;
    private int userId;
    private BigDecimal discountValue;
    private boolean used;

    /** @return "PERCENTAGE" or "FIXED" (value of {@code coupons.discount_type}) */
    public abstract String getType();

    /**
     * @param amount amount the coupon is applied to
     * @return discount in TL, never more than {@code amount}
     */
    public abstract BigDecimal calculateDiscount(BigDecimal amount);

    /** @return e.g. "%10 off" or "100 TL off" */
    public abstract String describe();

    /**
     * FACTORY by DB type.
     *
     * @param type "PERCENTAGE" or "FIXED"
     * @return empty coupon of the matching subclass
     */
    public static Coupon create(String type) {
        return "PERCENTAGE".equals(type) ? new PercentageCoupon() : new FixedAmountCoupon();
    }

    /** @return id */ public int getCouponId() { return couponId; }
    /** @param id id */ public void setCouponId(int id) { this.couponId = id; }
    /** @return code */ public String getCode() { return code; }
    /** @param c code */ public void setCode(String c) { this.code = c; }
    /** @return owner id */ public int getUserId() { return userId; }
    /** @param id owner id */ public void setUserId(int id) { this.userId = id; }
    /** @return percent or TL */ public BigDecimal getDiscountValue() { return discountValue; }
    /** @param v percent or TL */ public void setDiscountValue(BigDecimal v) { this.discountValue = v; }
    /** @return used flag */ public boolean isUsed() { return used; }
    /** @param u used flag */ public void setUsed(boolean u) { this.used = u; }
}
