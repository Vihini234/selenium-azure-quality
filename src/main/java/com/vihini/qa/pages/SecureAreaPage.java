package com.vihini.qa.pages;

import org.openqa.selenium.By;

/** Page shown after a successful login. */
public class SecureAreaPage extends BasePage {

    private static final By HEADING = By.cssSelector("div.example h2");
    private static final By FLASH_MESSAGE = By.id("flash");
    private static final By LOGOUT_BUTTON = By.cssSelector("a[href='/logout']");

    /**
     * Waits for the logout button, which exists only on this page. Without this, heading()
     * could read the login page's own "div.example h2" before the redirect finishes.
     */
    public SecureAreaPage() {
        waitVisible(LOGOUT_BUTTON);
    }

    public String heading() {
        return textOf(HEADING);
    }

    public String flashMessage() {
        return textOf(FLASH_MESSAGE);
    }

    public LoginPage logout() {
        click(LOGOUT_BUTTON);
        // Both pages have a #flash element: wait for the login form so flashMessage()
        // reads the new "logged out" message, not the old one from this page.
        return new LoginPage().waitUntilLoaded();
    }
}
