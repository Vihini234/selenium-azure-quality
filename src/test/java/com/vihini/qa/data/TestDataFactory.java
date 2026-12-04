package com.vihini.qa.data;

import com.vihini.qa.config.ConfigManager;
import com.vihini.qa.pages.inventory.ProductDetails;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * One place for test data, so tests describe behaviour and not values.
 * <ul>
 *   <li>Real accounts come from config/environment (never hard-coded here).</li>
 *   <li>Invalid data gets a unique suffix, so parallel tests never collide
 *       (this matters once tests create records in a database).</li>
 *   <li>Random values are always put into assertion messages so a failure can be reproduced.</li>
 * </ul>
 */
public final class TestDataFactory {

    public static final String DROPDOWN_PLACEHOLDER = "Please select an option";
    public static final String DROPDOWN_OPTION_1 = "Option 1";
    public static final String DROPDOWN_OPTION_2 = "Option 2";

    private TestDataFactory() { }

    /** The configured test account (password from TEST_USER_PASSWORD / Key Vault for real apps). */
    public static Credentials validUser() {
        return new Credentials(ConfigManager.get("testUser"), ConfigManager.get("testUserPassword"));
    }

    public static Credentials validUserWithWrongPassword() {
        return new Credentials(validUser().username(), "wrong-" + uniqueSuffix());
    }

    public static Credentials unknownUserWithValidPassword() {
        return new Credentials("no-such-user-" + uniqueSuffix(), validUser().password());
    }

    public static Credentials blankCredentials() {
        return new Credentials("", "");
    }

    /** A random number of elements to add, 2..5: catches off-by-one bugs a fixed 1 would hide. */
    public static int elementsToAdd() {
        return ThreadLocalRandom.current().nextInt(2, 6);
    }

    /**
     * A product with a unique SKU (QA-1A2B3C4D), so parallel tests never touch each other's rows,
     * and cleanup can delete exactly what a test created. Name carries the SKU for easy searching.
     */
    public static ProductDetails newProduct() {
        String sku = "QA-" + uniqueSuffix().toUpperCase();
        int quantity = ThreadLocalRandom.current().nextInt(1, 500);
        BigDecimal price = BigDecimal.valueOf(ThreadLocalRandom.current().nextInt(100, 100_000), 2); // 1.00..999.99
        return new ProductDetails(sku, "QA product " + sku, quantity, price);
    }

    private static String uniqueSuffix() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
