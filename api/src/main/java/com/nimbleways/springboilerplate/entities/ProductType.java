package com.nimbleways.springboilerplate.entities;

/**
 * Enum representing the different product types according to Cahier de charges
 */
public enum ProductType {
    /**
     * NORMAL products have no special characteristics.
     * When out of stock, a delay is announced to customers.
     */
    NORMAL,

    /**
     * SEASONAL products are only available during certain periods of the year.
     * When out of stock, if the delivery delay exceeds the availability season,
     * the product is considered unavailable and customers are notified.
     */
    SEASONAL,

    /**
     * EXPIRABLE products have an expiration date.
     * They can be sold normally until the expiration date,
     * but are no longer available once expired.
     */
    EXPIRABLE
}
