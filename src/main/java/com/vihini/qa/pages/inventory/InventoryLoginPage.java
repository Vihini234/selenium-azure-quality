package com.vihini.qa.pages.inventory;

import com.vihini.qa.pages.BasePage;
import org.openqa.selenium.By;

/** Login page of the inventory app (/login). */
public class InventoryLoginPage extends BasePage {

    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN_BUTTON = By.id("login-button");
    private static final By FLASH_MESSAGE = By.id("flash");

    public InventoryLoginPage open() {
        open("/login");
        return waitUntilLoaded();
    }

    public InventoryLoginPage waitUntilLoaded() {
        waitVisible(LOGIN_BUTTON);
        return this;
    }

    public ProductListPage loginAs(String username, String password) {
        submit(username, password);
        return new ProductListPage();
    }

    public InventoryLoginPage loginExpectingError(String username, String password) {
        submit(username, password);
        return waitUntilLoaded();
    }

    public String flashMessage() {
        return textOf(FLASH_MESSAGE);
    }

    private void submit(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        clickAndWaitForNewPage(LOGIN_BUTTON);
    }
}
