package com.vihini.qa.db;

import com.vihini.qa.config.ConfigManager;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Plain JDBC access to the app's Azure SQL database, used to check that UI actions
 * really reached the database (and to seed/clean test data).
 * <ul>
 *   <li>Credentials: config keys dbUrl / qaDbUser / qaDbPassword, i.e. the environment
 *       variables DB_URL, QA_DB_USER, QA_DB_PASSWORD (Key Vault in the pipeline).
 *       qa_tests is its own least-privilege database user, not the app's or the admin's.</li>
 *   <li>Every query is a PreparedStatement: values are sent separately from the SQL text.</li>
 *   <li>A new connection per call, closed by try-with-resources: no state shared between
 *       parallel tests. Fine for a handful of queries per test.</li>
 * </ul>
 */
public final class DbClient {

    private static final String PRODUCT_COLUMNS =
            "id, sku, name, quantity, unit_price, created_by, created_at, updated_by, updated_at";

    private final String url;
    private final String user;
    private final String password;

    private DbClient(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static DbClient fromConfig() {
        return new DbClient(ConfigManager.get("dbUrl"), ConfigManager.get("qaDbUser"),
                ConfigManager.get("qaDbPassword"));
    }

    public Optional<ProductRow> findProductBySku(String sku) {
        String sql = "SELECT " + PRODUCT_COLUMNS + " FROM products WHERE sku = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sku);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(toProduct(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Query failed: " + sql, e);
        }
    }

    public int countProductsBySku(String sku) {
        String sql = "SELECT COUNT(*) FROM products WHERE sku = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sku);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Query failed: " + sql, e);
        }
    }

    /** Seeds a product directly, bypassing the UI: fast, and independent of the create screen. */
    public void insertProduct(String sku, String name, int quantity, BigDecimal unitPrice) {
        String sql = "INSERT INTO products (sku, name, quantity, unit_price, created_by) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sku);
            ps.setString(2, name);
            ps.setInt(3, quantity);
            ps.setBigDecimal(4, unitPrice);
            ps.setString(5, "qa-seed");
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Insert failed for SKU " + sku, e);
        }
    }

    /** Test cleanup. Returns how many rows were deleted. */
    public int deleteProductBySku(String sku) {
        String sql = "DELETE FROM products WHERE sku = ?";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, sku);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Delete failed for SKU " + sku, e);
        }
    }

    private Connection connect() throws SQLException {
        // java.sql.DriverManager, not our WebDriver DriverManager: hence the full name.
        return java.sql.DriverManager.getConnection(url, user, password);
    }

    private static ProductRow toProduct(ResultSet rs) throws SQLException {
        return new ProductRow(
                rs.getInt("id"),
                rs.getString("sku"),
                rs.getString("name"),
                rs.getInt("quantity"),
                rs.getBigDecimal("unit_price"),
                rs.getString("created_by"),
                rs.getObject("created_at", LocalDateTime.class),
                rs.getString("updated_by"),
                rs.getObject("updated_at", LocalDateTime.class));
    }
}
