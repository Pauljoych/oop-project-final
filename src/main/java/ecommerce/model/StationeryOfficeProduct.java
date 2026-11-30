package ecommerce.model;

import java.math.BigDecimal;

/** Product in the "Stationery and Office" category. */
public class StationeryOfficeProduct extends Product {
    /** Creates a new {@code StationeryOfficeProduct}. */
    public StationeryOfficeProduct() { }

    @Override public Category getCategory() { return Category.STATIONERY_OFFICE; }
    @Override public BigDecimal getDefaultVatRate() { return new BigDecimal("10.00"); }
}
