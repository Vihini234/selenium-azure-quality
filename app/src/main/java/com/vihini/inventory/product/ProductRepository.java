package com.vihini.inventory.product;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * All SQL for products, in one place. Named parameters (:sku) are sent separately
 * from the SQL text, so user input can never change the query (no SQL injection).
 */
@Repository
public class ProductRepository {

    private static final String COLUMNS = "id, sku, name, quantity, unit_price";

    private final JdbcClient jdbc;

    public ProductRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    /** Case-insensitive search on name or SKU; empty query lists everything (max 100 rows). */
    public List<Product> search(String query) {
        String pattern = "%" + escapeLike(query == null ? "" : query.trim()) + "%";
        return jdbc.sql("SELECT TOP 100 " + COLUMNS + " FROM products"
                        + " WHERE name LIKE :pattern ESCAPE '\\' OR sku LIKE :pattern ESCAPE '\\'"
                        + " ORDER BY name")
                .param("pattern", pattern)
                .query(Product.class)
                .list();
    }

    public Optional<Product> findById(int id) {
        return jdbc.sql("SELECT " + COLUMNS + " FROM products WHERE id = :id")
                .param("id", id)
                .query(Product.class)
                .optional();
    }

    public boolean skuExists(String sku) {
        return jdbc.sql("SELECT COUNT(*) FROM products WHERE sku = :sku")
                .param("sku", sku)
                .query(Integer.class)
                .single() > 0;
    }

    /** Returns the new product id. */
    public int create(ProductForm form, String username) {
        KeyHolder keys = new GeneratedKeyHolder();
        jdbc.sql("INSERT INTO products (sku, name, quantity, unit_price, created_by)"
                        + " VALUES (:sku, :name, :quantity, :unitPrice, :username)")
                .param("sku", form.getSku())
                .param("name", form.getName())
                .param("quantity", form.getQuantity())
                .param("unitPrice", form.getUnitPrice())
                .param("username", username)
                .update(keys, "id");
        return keys.getKey().intValue();
    }

    /** SKU is the product's identity and is not changed by an edit. */
    public void update(int id, ProductForm form, String username) {
        jdbc.sql("UPDATE products SET name = :name, quantity = :quantity, unit_price = :unitPrice,"
                        + " updated_by = :username, updated_at = SYSUTCDATETIME() WHERE id = :id")
                .param("name", form.getName())
                .param("quantity", form.getQuantity())
                .param("unitPrice", form.getUnitPrice())
                .param("username", username)
                .param("id", id)
                .update();
    }

    /** "50%" should search for the text 50%, not "50 followed by anything". */
    private static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_").replace("[", "\\[");
    }
}
