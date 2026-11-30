package ecommerce.model;

import java.math.BigDecimal;

/** Coupon giving a fixed TL amount off. */
public class FixedAmountCoupon extends Coupon {
    /** Creates a new {@code FixedAmountCoupon}. */
    public FixedAmountCoupon() { }

    @Override public String getType() { return "FIXED"; }

    @Override
    public BigDecimal calculateDiscount(BigDecimal amount) { return getDiscountValue().min(amount); }

    @Override public String describe() { return getDiscountValue().toPlainString() + " TL off"; }
}
