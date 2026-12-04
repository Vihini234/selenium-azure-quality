package com.vihini.inventory.product;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * What the create/edit form sends. The validation rules here mirror the database
 * constraints in V1__create_users_and_products.sql, so the user sees a friendly
 * message instead of a database error.
 * A mutable class (not a record) because Spring binds form fields through setters.
 */
public class ProductForm {

    @NotBlank(message = "SKU is required")
    @Size(max = 30, message = "SKU must be at most 30 characters")
    @Pattern(regexp = "[A-Z0-9-]*", message = "SKU may only contain A-Z, 0-9 and -")
    private String sku;

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;

    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    @Max(value = 1_000_000, message = "Quantity must be at most 1,000,000")
    private Integer quantity;

    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.00", message = "Unit price cannot be negative")
    @Digits(integer = 8, fraction = 2, message = "Unit price must have at most 2 decimals")
    private BigDecimal unitPrice;

    public static ProductForm from(Product p) {
        ProductForm form = new ProductForm();
        form.setSku(p.sku());
        form.setName(p.name());
        form.setQuantity(p.quantity());
        form.setUnitPrice(p.unitPrice());
        return form;
    }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku == null ? null : sku.trim().toUpperCase(); }

    public String getName() { return name; }
    public void setName(String name) { this.name = name == null ? null : name.trim(); }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
}
