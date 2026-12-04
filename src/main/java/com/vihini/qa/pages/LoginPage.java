package com.vihini.qa.pages;

import org.openqa.selenium.By;

/**
 * Login page of the practice app (the-internet.herokuapp.com/login).
 * Swap the locators when you move to your own app under test.
 */
public class LoginPage extends BasePage {

    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By FLASH_MESSAGE = By.id("flash");

    public LoginPage open() {
        open("/login");
        return waitUntilLoaded();
    }

    /** Waits for the login form; used after open() and after logout redirects here. */
    public LoginPage waitUntilLoaded() {
        waitVisible(USERNAME);
        return this;
    }

    public SecureAreaPage loginAs(String username, String password) {
        submit(username, password);
        return new SecureAreaPage();
    }

    /** Use for negative tests: stays on the login page. */
    public LoginPage loginExpectingError(String username, String password) {
        submit(username, password);
        return this;
    }

    public String flashMessage() {
        return textOf(FLASH_MESSAGE);
    }

    public boolean isLoaded() {
        return isDisplayed(USERNAME) && isDisplayed(LOGIN_BUTTON);
    }

    private void submit(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
    }
}
