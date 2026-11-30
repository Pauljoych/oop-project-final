package ecommerce.model;

import java.math.BigDecimal;

/** Product in the "Home and Furniture" category. */
public class HomeFurnitureProduct extends Product {
    /** Creates a new {@code HomeFurnitureProduct}. */
    public HomeFurnitureProduct() { }

    @Override public Category getCategory() { return Category.HOME_FURNITURE; }
    @Override public BigDecimal getDefaultVatRate() { return new BigDecimal("20.00"); }
}
