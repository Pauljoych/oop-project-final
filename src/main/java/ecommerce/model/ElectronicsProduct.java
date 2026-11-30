package ecommerce.model;

import java.math.BigDecimal;

/** Product in the "Electronics" category. */
public class ElectronicsProduct extends Product {
    /** Creates a new {@code ElectronicsProduct}. */
    public ElectronicsProduct() { }

    @Override public Category getCategory() { return Category.ELECTRONICS; }
    @Override public BigDecimal getDefaultVatRate() { return new BigDecimal("20.00"); }
}
