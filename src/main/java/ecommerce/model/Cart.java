package ecommerce.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * A user's shopping cart and its price rules.
 * <ol>
 *   <li>subtotal = sum(price * qty); vat = sum(price * vat% * qty)</li>
 *   <li>discount = coupon.calculateDiscount(subtotal + vat), 0 without coupon</li>
 *   <li>shipping = 0 if (subtotal + vat - discount) &gt;= {@link #FREE_SHIPPING_THRESHOLD}, else {@link #SHIPPING_FEE}</li>
 *   <li>total = subtotal + vat - discount + shipping</li>
 * </ol>
 */
public class Cart {
    /** Creates a new {@code Cart}. */
    public Cart() { }

    /** Flat shipping fee in TL. */
    public static final BigDecimal SHIPPING_FEE = new BigDecimal("49.90");
    /** Amount (after discount, incl. VAT) from which shipping is free. */
    public static final BigDecimal FREE_SHIPPING_THRESHOLD = new BigDecimal("500.00");

    /**
     * One cart line.
     *
     * @param product  product
     * @param quantity quantity (&gt; 0)
     */
    public record Item(Product product, int quantity) { }

    private final List<Item> items = new ArrayList<>();

    /** @param item line to add */
    public void add(Item item) { items.add(item); }
    /** @return lines */
    public List<Item> getItems() { return items; }
    /** @return true if empty */
    public boolean isEmpty() { return items.isEmpty(); }

    /** @return sum of price * qty, excl. VAT */
    public BigDecimal subtotal() {
        BigDecimal sum = BigDecimal.ZERO;
        for (Item i : items) { sum = sum.add(i.product().getPrice().multiply(BigDecimal.valueOf(i.quantity()))); }
        return sum.setScale(2, RoundingMode.HALF_UP);
    }

    /** @return total VAT (= sum of VAT-included line totals - subtotal, so totals always add up) */
    public BigDecimal vatTotal() {
        BigDecimal withVat = BigDecimal.ZERO;
        for (Item i : items) { withVat = withVat.add(lineTotal(i)); }
        return withVat.subtract(subtotal());
    }

    /**
     * @param item cart line
     * @return unit price incl. VAT * quantity
     */
    public static BigDecimal lineTotal(Item item) {
        return item.product().getPriceWithVat().multiply(BigDecimal.valueOf(item.quantity()));
    }

    /**
     * @param coupon coupon or null
     * @return discount (rule 2)
     */
    public BigDecimal discount(Coupon coupon) {
        return coupon == null ? BigDecimal.ZERO.setScale(2) : coupon.calculateDiscount(subtotal().add(vatTotal()));
    }

    /**
     * @param coupon coupon or null
     * @return shipping fee (rule 3)
     */
    public BigDecimal shipping(Coupon coupon) {
        BigDecimal afterDiscount = subtotal().add(vatTotal()).subtract(discount(coupon));
        return afterDiscount.compareTo(FREE_SHIPPING_THRESHOLD) >= 0 ? BigDecimal.ZERO.setScale(2) : SHIPPING_FEE;
    }

    /**
     * @param coupon coupon or null
     * @return amount to pay (rule 4)
     */
    public BigDecimal total(Coupon coupon) {
        return subtotal().add(vatTotal()).subtract(discount(coupon)).add(shipping(coupon));
    }
}
