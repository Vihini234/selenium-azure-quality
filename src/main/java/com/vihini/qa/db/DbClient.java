package com.vihini.qa.db;

import com.vihini.qa.config.ConfigManager;
import org.openqa.selenium.support.ui.FluentWait;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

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

    /**
     * Azure SQL error numbers that mean "try again shortly", not "you did something wrong":
     * 40613 database not currently available (e.g. resuming from auto-pause),
     * 40197 service error during failover/upgrade, 40501 service busy.
     */
    private static final Set<Integer> TRANSIENT_ERRORS = Set.of(40613, 40197, 40501);
    private static final Duration WAKE_UP_TIMEOUT = Duration.ofSeconds(90);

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

    /**
     * Opens a connection. If Azure SQL answers "not available yet" (a paused serverless
     * database resuming, or a short failover), wait for it ONCE, up to WAKE_UP_TIMEOUT,
     * then give up. Any other error (wrong password, firewall) fails immediately:
     * retrying those would only hide a real problem.
     */
    private Connection connect() throws SQLException {
        try {
            return open();
        } catch (SQLException e) {
            if (!isDatabaseWakingUp(e)) {
                throw e;
            }
            System.err.println("[DbClient] Azure SQL not available yet (error " + e.getErrorCode()
                    + "), waiting up to " + WAKE_UP_TIMEOUT.toSeconds() + " s for it to resume");
            return waitForDatabase();
        }
    }

    /** Explicit wait (FluentWait), not a sleep: polls until a connection opens or the timeout hits. */
    private Connection waitForDatabase() {
        return new FluentWait<>(this)
                .withTimeout(WAKE_UP_TIMEOUT)
                .pollingEvery(Duration.ofSeconds(5))
                .withMessage("Azure SQL did not resume within " + WAKE_UP_TIMEOUT.toSeconds() + " s")
                .until(client -> {
                    try {
                        return client.open();
                    } catch (SQLException e) {
                        if (isDatabaseWakingUp(e)) {
                            return null; // keep waiting
                        }
                        throw new IllegalStateException("Database connection failed while waiting", e);
                    }
                });
    }

    private Connection open() throws SQLException {
        // java.sql.DriverManager, not our WebDriver DriverManager: hence the full name.
        return java.sql.DriverManager.getConnection(url, user, password);
    }

    private static boolean isDatabaseWakingUp(SQLException e) {
        return TRANSIENT_ERRORS.contains(e.getErrorCode());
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
