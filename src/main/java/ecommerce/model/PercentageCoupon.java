package ecommerce.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Coupon giving a percentage off. */
public class PercentageCoupon extends Coupon {
    /** Creates a new {@code PercentageCoupon}. */
    public PercentageCoupon() { }

    @Override public String getType() { return "PERCENTAGE"; }

    @Override
    public BigDecimal calculateDiscount(BigDecimal amount) {
        return amount.multiply(getDiscountValue()).movePointLeft(2).setScale(2, RoundingMode.HALF_UP);
    }

    @Override public String describe() { return "%" + getDiscountValue().stripTrailingZeros().toPlainString() + " off"; }
}
