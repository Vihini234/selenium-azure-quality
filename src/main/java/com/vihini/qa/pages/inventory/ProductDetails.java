package com.vihini.qa.pages.inventory;

import java.math.BigDecimal;

/** What a user types into the product form. Built by TestDataFactory in tests. */
public record ProductDetails(String sku, String name, int quantity, BigDecimal unitPrice) {

    public ProductDetails withQuantity(int newQuantity) {
        return new ProductDetails(sku, name, newQuantity, unitPrice);
    }

    public ProductDetails withUnitPrice(BigDecimal newPrice) {
        return new ProductDetails(sku, name, quantity, newPrice);
    }
}
