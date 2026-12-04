package com.vihini.qa.inventory;

import com.vihini.qa.base.BaseTest;
import com.vihini.qa.data.Credentials;
import com.vihini.qa.data.TestDataFactory;
import com.vihini.qa.db.DbClient;
import com.vihini.qa.pages.inventory.InventoryLoginPage;
import com.vihini.qa.pages.inventory.ProductListPage;
import org.testng.annotations.AfterMethod;

import java.util.ArrayList;
import java.util.List;

/**
 * Base for tests against the inventory app: logs in and cleans up test data.
 * <p>
 * Why a ThreadLocal list and not a normal field? With parallel="methods", TestNG runs
 * all methods of a class on ONE shared instance, from several threads. A plain List
 * field would mix up SKUs from different tests (and is not thread-safe).
 */
public abstract class InventoryBaseTest extends BaseTest {

    private static final ThreadLocal<List<String>> CREATED_SKUS = ThreadLocal.withInitial(ArrayList::new);

    /**
     * Created on use, not as a field: a missing QA_DB_USER then fails the test with
     * "No value for config key: qaDbUser" instead of breaking class creation.
     */
    protected DbClient db() {
        return DbClient.fromConfig();
    }

    protected ProductListPage loginAsTestUser() {
        Credentials user = TestDataFactory.validUser();
        return new InventoryLoginPage().open().loginAs(user.username(), user.password());
    }

    /** Register a SKU this test creates (or might create), so it is deleted afterwards. */
    protected String track(String sku) {
        CREATED_SKUS.get().add(sku);
        return sku;
    }

    /** Runs even when the test failed, so a failure never leaves data behind for the next run. */
    @AfterMethod(alwaysRun = true)
    public void deleteTestData() {
        try {
            List<String> skus = CREATED_SKUS.get();
            if (!skus.isEmpty()) {
                DbClient db = db();
                skus.forEach(db::deleteProductBySku);
            }
        } finally {
            CREATED_SKUS.remove();
        }
    }
}
