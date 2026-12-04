package com.vihini.qa.inventory;

import com.vihini.qa.data.TestDataFactory;
import com.vihini.qa.db.ProductRow;
import com.vihini.qa.pages.inventory.ProductDetails;
import com.vihini.qa.pages.inventory.ProductFormPage;
import com.vihini.qa.pages.inventory.ProductListPage;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * UI + database tests: the UI action is done through Selenium, and the result is
 * checked directly in Azure SQL with JDBC (and the other way round for search).
 * A UI can show "Saved!" while nothing was stored; only the database can prove it.
 * <p>
 * No waits are needed before the DB checks: the app redirects only after the
 * transaction has committed, and Selenium waits for that new page.
 */
public class ProductDatabaseTests extends InventoryBaseTest {

    @Test(groups = {"smoke", "regression"},
          description = "Creating a product in the UI stores one row with the same values and the author")
    public void createdProductIsStoredInDatabase() {
        ProductDetails product = TestDataFactory.newProduct();
        track(product.sku());

        ProductListPage list = loginAsTestUser().newProduct().fill(product).save();

        assertEquals(list.flashMessage(), "Product " + product.sku() + " created");
        ProductRow row = db().findProductBySku(product.sku())
                .orElseThrow(() -> new AssertionError("No row in DB for " + product.sku()));
        assertEquals(row.name(), product.name());
        assertEquals(row.quantity(), product.quantity());
        assertPriceEquals(row.unitPrice(), product.unitPrice());
        assertEquals(row.createdBy(), TestDataFactory.validUser().username(), "created_by should be the logged-in user");
        assertEquals(db().countProductsBySku(product.sku()), 1, "Exactly one row expected");
    }

    @Test(groups = {"regression"},
          description = "Editing a product in the UI updates the row and records who changed it")
    public void editedProductIsUpdatedInDatabase() {
        ProductDetails original = TestDataFactory.newProduct();
        db().insertProduct(track(original.sku()), original.name(), original.quantity(), original.unitPrice());
        ProductDetails changed = original.withQuantity(original.quantity() + 7).withUnitPrice(new BigDecimal("12.34"));

        ProductFormPage form = loginAsTestUser().search(original.sku()).edit(original.sku());
        assertTrue(form.isSkuReadOnly(), "SKU must not be editable");
        ProductListPage list = form.fill(changed).save();

        assertEquals(list.flashMessage(), "Product " + original.sku() + " updated");
        ProductRow row = db().findProductBySku(original.sku()).orElseThrow();
        assertEquals(row.quantity(), changed.quantity());
        assertPriceEquals(row.unitPrice(), changed.unitPrice());
        assertEquals(row.updatedBy(), TestDataFactory.validUser().username());
        assertNotNull(row.updatedAt(), "updated_at should be set by the edit");
        assertTrue(!row.updatedAt().isBefore(row.createdAt()), "updated_at must not be before created_at");
    }

    @Test(groups = {"regression"},
          description = "A product inserted in the database is found by UI search with the same values")
    public void productInDatabaseIsFoundBySearch() {
        ProductDetails product = TestDataFactory.newProduct();
        db().insertProduct(track(product.sku()), product.name(), product.quantity(), product.unitPrice());

        ProductListPage results = loginAsTestUser().search(product.sku().toLowerCase()); // search is case-insensitive

        assertTrue(results.isListed(product.sku()), product.sku() + " should be in the search results");
        assertEquals(results.nameOf(product.sku()), product.name());
        assertEquals(results.quantityOf(product.sku()), product.quantity());
        assertPriceEquals(results.unitPriceOf(product.sku()), product.unitPrice());
    }

    @Test(groups = {"regression"},
          description = "Negative: a product with a negative quantity is rejected and nothing is stored")
    public void invalidProductIsNotStored() {
        ProductDetails invalid = TestDataFactory.newProduct().withQuantity(-5);
        track(invalid.sku()); // in case of a bug that does save it: still cleaned up

        ProductFormPage form = loginAsTestUser().newProduct().fill(invalid).saveExpectingErrors();

        assertEquals(form.errorFor("quantity"), "Quantity cannot be negative");
        assertEquals(db().countProductsBySku(invalid.sku()), 0, "Invalid product must not reach the database");
    }

    @Test(groups = {"regression"},
          description = "Negative: a duplicate SKU is rejected and the existing row is unchanged")
    public void duplicateSkuIsNotStoredTwice() {
        ProductDetails existing = TestDataFactory.newProduct();
        db().insertProduct(track(existing.sku()), existing.name(), existing.quantity(), existing.unitPrice());
        ProductDetails duplicate = new ProductDetails(existing.sku(), "Another name", 1, BigDecimal.ONE);

        ProductFormPage form = loginAsTestUser().newProduct().fill(duplicate).saveExpectingErrors();

        assertEquals(form.errorFor("sku"), "A product with this SKU already exists");
        assertEquals(db().countProductsBySku(existing.sku()), 1, "Still exactly one row");
        assertEquals(db().findProductBySku(existing.sku()).orElseThrow().name(), existing.name(),
                "The existing product must not be overwritten");
    }

    /** 12.5 and 12.50 are the same price: compare numerically, not with equals(). */
    private static void assertPriceEquals(BigDecimal actual, BigDecimal expected) {
        assertEquals(actual.compareTo(expected), 0, "Price: expected " + expected + " but was " + actual);
    }
}
