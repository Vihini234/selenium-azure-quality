package com.vihini.qa.pages.inventory;

import com.vihini.qa.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

import java.math.BigDecimal;

/** /products: search results, flash messages, links to create and edit. */
public class ProductListPage extends BasePage {

    private static final By NEW_PRODUCT = By.id("new-product");
    private static final By SEARCH_INPUT = By.id("search-input");
    private static final By SEARCH_BUTTON = By.id("search-button");
    private static final By NO_RESULTS = By.id("no-results");
    private static final By FLASH_MESSAGE = By.id("flash");
    private static final By CURRENT_USER = By.id("current-user");
    private static final By LOGOUT_BUTTON = By.id("logout-button");

    /** Waits for an element that exists only on this page. */
    public ProductListPage() {
        waitVisible(NEW_PRODUCT);
    }

    public ProductListPage search(String query) {
        type(SEARCH_INPUT, query);
        clickAndWaitForNewPage(SEARCH_BUTTON);
        return new ProductListPage();
    }

    public boolean isListed(String sku) {
        return isDisplayed(row(sku));
    }

    public boolean showsNoResults() {
        return isDisplayed(NO_RESULTS);
    }

    public String nameOf(String sku) {
        return cell(sku, "name");
    }

    public int quantityOf(String sku) {
        return Integer.parseInt(cell(sku, "quantity"));
    }

    public BigDecimal unitPriceOf(String sku) {
        return new BigDecimal(cell(sku, "price"));
    }

    public String flashMessage() {
        return textOf(FLASH_MESSAGE);
    }

    public String currentUser() {
        return textOf(CURRENT_USER);
    }

    public ProductFormPage newProduct() {
        clickAndWaitForNewPage(NEW_PRODUCT);
        return new ProductFormPage();
    }

    public ProductFormPage edit(String sku) {
        clickAndWaitForNewPage(By.cssSelector("tr[data-sku='" + sku + "'] a.edit"));
        return new ProductFormPage();
    }

    public InventoryLoginPage logout() {
        clickAndWaitForNewPage(LOGOUT_BUTTON);
        return new InventoryLoginPage().waitUntilLoaded();
    }

    private String cell(String sku, String column) {
        WebElement row = waitVisible(row(sku));
        return row.findElement(By.cssSelector("td." + column)).getText().trim();
    }

    /** Rows carry data-sku, so tests never depend on row order. */
    private static By row(String sku) {
        return By.cssSelector("tr[data-sku='" + sku + "']");
    }
}
