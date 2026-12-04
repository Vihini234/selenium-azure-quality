package com.vihini.inventory.product;

import java.math.BigDecimal;

/** One row of the products table, as shown in the UI. */
public record Product(int id, String sku, String name, int quantity, BigDecimal unitPrice) {
}
