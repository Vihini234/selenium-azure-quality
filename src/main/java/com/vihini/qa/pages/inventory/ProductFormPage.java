package com.vihini.qa.pages.inventory;

import com.vihini.qa.pages.BasePage;
import org.openqa.selenium.By;

/** Create and edit form (/products/new, /products/{id}/edit). */
public class ProductFormPage extends BasePage {

    private static final By SKU = By.id("sku");
    private static final By NAME = By.id("name");
    private static final By QUANTITY = By.id("quantity");
    private static final By UNIT_PRICE = By.id("unitPrice");
    private static final By SAVE_BUTTON = By.id("save-button");

    public ProductFormPage() {
        waitVisible(SAVE_BUTTON);
    }

    /** Fills every field. On the edit form the SKU is read-only, so it is skipped there. */
    public ProductFormPage fill(ProductDetails product) {
        if (!isSkuReadOnly()) {
            type(SKU, product.sku());
        }
        type(NAME, product.name());
        type(QUANTITY, String.valueOf(product.quantity()));
        type(UNIT_PRICE, product.unitPrice().toPlainString());
        return this;
    }

    public ProductListPage save() {
        clickAndWaitForNewPage(SAVE_BUTTON);
        return new ProductListPage();
    }

    /** For negative tests: the server re-renders this form with error messages. */
    public ProductFormPage saveExpectingErrors() {
        clickAndWaitForNewPage(SAVE_BUTTON);
        return new ProductFormPage();
    }

    /** Error shown under a field: "sku", "name", "quantity" or "unitPrice". */
    public String errorFor(String field) {
        return textOf(By.id(field + "-error"));
    }

    public boolean isSkuReadOnly() {
        return waitVisible(SKU).getDomAttribute("readonly") != null;
    }
}
