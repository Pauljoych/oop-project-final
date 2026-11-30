package ecommerce.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Abstract product; one subclass per {@link Category} (INHERITANCE / POLYMORPHISM).
 * Create instances with {@link #create(Category)}.
 */
public abstract class Product {
    /** Creates a new {@code Product}. */
    protected Product() { }

    /** The three fixed categories; {@code id} matches {@code categories.category_id}. */
    public enum Category {
        /** Home and Furniture. */ HOME_FURNITURE(1, "Home and Furniture"),
        /** Stationery and Office. */ STATIONERY_OFFICE(2, "Stationery and Office"),
        /** Electronics. */ ELECTRONICS(3, "Electronics");

        private final int id;
        private final String displayName;
        Category(int id, String displayName) { this.id = id; this.displayName = displayName; }
        /** @return DB id */ public int getId() { return id; }
        /** @return display name */ public String getDisplayName() { return displayName; }

        /**
         * @param id DB id
         * @return matching category
         */
        public static Category fromId(int id) {
            for (Category c : values()) { if (c.id == id) { return c; } }
            throw new IllegalArgumentException("Unknown category id: " + id);
        }
    }

    /** Stored in {@code products.item_condition}. */
    public enum Condition {
        /** Brand new. */ NEW,
        /** Used. */ SECOND_HAND
    }

    private int productId;
    private int sellerId;
    private String sellerName;
    private String name;
    private BigDecimal price;          // excl. VAT
    private Condition condition = Condition.NEW;
    private BigDecimal vatRate;        // percent, e.g. 20.00
    private int stockQuantity;
    private BigDecimal avgRating = BigDecimal.ZERO;
    private int ratingCount;
    private boolean active = true;

    /** @return category of the concrete subclass */
    public abstract Category getCategory();

    /** @return default VAT percent for this category */
    public abstract BigDecimal getDefaultVatRate();

    /**
     * FACTORY: right subclass for a category.
     *
     * @param category category
     * @return empty product of that type
     */
    public static Product create(Category category) {
        switch (category) {
            case HOME_FURNITURE:    return new HomeFurnitureProduct();
            case STATIONERY_OFFICE: return new StationeryOfficeProduct();
            default:                return new ElectronicsProduct();
        }
    }

    /** @return unit price including VAT, 2 decimals */
    public BigDecimal getPriceWithVat() {
        return price.multiply(BigDecimal.ONE.add(vatRate.movePointLeft(2))).setScale(2, RoundingMode.HALF_UP);
    }

    /** @return id */ public int getProductId() { return productId; }
    /** @param id id */ public void setProductId(int id) { this.productId = id; }
    /** @return seller user id */ public int getSellerId() { return sellerId; }
    /** @param id seller user id */ public void setSellerId(int id) { this.sellerId = id; }
    /** @return seller full name (display only) */ public String getSellerName() { return sellerName; }
    /** @param n seller full name */ public void setSellerName(String n) { this.sellerName = n; }
    /** @return name */ public String getName() { return name; }
    /** @param n name */ public void setName(String n) { this.name = n; }
    /** @return price excl. VAT */ public BigDecimal getPrice() { return price; }
    /** @param p price excl. VAT */ public void setPrice(BigDecimal p) { this.price = p; }
    /** @return condition */ public Condition getCondition() { return condition; }
    /** @param c condition */ public void setCondition(Condition c) { this.condition = c; }
    /** @return VAT percent */ public BigDecimal getVatRate() { return vatRate; }
    /** @param v VAT percent */ public void setVatRate(BigDecimal v) { this.vatRate = v; }
    /** @return stock */ public int getStockQuantity() { return stockQuantity; }
    /** @param q stock */ public void setStockQuantity(int q) { this.stockQuantity = q; }
    /** @return average rating */ public BigDecimal getAvgRating() { return avgRating; }
    /** @param r average rating */ public void setAvgRating(BigDecimal r) { this.avgRating = r; }
    /** @return number of ratings */ public int getRatingCount() { return ratingCount; }
    /** @param c number of ratings */ public void setRatingCount(int c) { this.ratingCount = c; }
    /** @return false if deleted */ public boolean isActive() { return active; }
    /** @param a active flag */ public void setActive(boolean a) { this.active = a; }
}
