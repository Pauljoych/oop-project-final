package ecommerce.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** A completed purchase (always Cash on Delivery, always DELIVERED). */
public class Order {
    /** Creates a new {@code Order}. */
    public Order() { }

    /**
     * One product line, a snapshot of the product at purchase time.
     *
     * @param orderId     order the line belongs to
     * @param productId   product
     * @param sellerId    seller (for sales history)
     * @param productName name at purchase time
     * @param unitPrice   price excl. VAT
     * @param vatRate     VAT percent
     * @param quantity    quantity
     * @param lineTotal   unit price incl. VAT * quantity
     */
    public record Item(int orderId, int productId, int sellerId, String productName, BigDecimal unitPrice,
                       BigDecimal vatRate, int quantity, BigDecimal lineTotal) { }

    private int orderId;
    private int customerId;
    private BigDecimal subtotal;
    private BigDecimal vatTotal;
    private BigDecimal shippingFee;
    private BigDecimal discount;
    private BigDecimal total;
    private Integer couponId;
    private boolean spinUsed;
    private LocalDateTime createdAt;
    private final List<Item> items = new ArrayList<>();

    /** @return id */ public int getOrderId() { return orderId; }
    /** @param id id */ public void setOrderId(int id) { this.orderId = id; }
    /** @return customer id */ public int getCustomerId() { return customerId; }
    /** @param id customer id */ public void setCustomerId(int id) { this.customerId = id; }
    /** @return subtotal */ public BigDecimal getSubtotal() { return subtotal; }
    /** @param v subtotal */ public void setSubtotal(BigDecimal v) { this.subtotal = v; }
    /** @return VAT */ public BigDecimal getVatTotal() { return vatTotal; }
    /** @param v VAT */ public void setVatTotal(BigDecimal v) { this.vatTotal = v; }
    /** @return shipping */ public BigDecimal getShippingFee() { return shippingFee; }
    /** @param v shipping */ public void setShippingFee(BigDecimal v) { this.shippingFee = v; }
    /** @return discount */ public BigDecimal getDiscount() { return discount; }
    /** @param v discount */ public void setDiscount(BigDecimal v) { this.discount = v; }
    /** @return total */ public BigDecimal getTotal() { return total; }
    /** @param v total */ public void setTotal(BigDecimal v) { this.total = v; }
    /** @return coupon id or null */ public Integer getCouponId() { return couponId; }
    /** @param id coupon id or null */ public void setCouponId(Integer id) { this.couponId = id; }
    /** @return true if the wheel was spun for this order */ public boolean isSpinUsed() { return spinUsed; }
    /** @param b spin used */ public void setSpinUsed(boolean b) { this.spinUsed = b; }
    /** @return created time */ public LocalDateTime getCreatedAt() { return createdAt; }
    /** @param t created time */ public void setCreatedAt(LocalDateTime t) { this.createdAt = t; }
    /** @return items (mutable) */ public List<Item> getItems() { return items; }
}
