package com.vihini.qa.pages;

import com.vihini.qa.config.ConfigManager;
import com.vihini.qa.driver.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * Shared actions for all page objects. Every interaction waits explicitly
 * for the element's state, so there is no Thread.sleep anywhere.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage() {
        this.driver = DriverManager.getDriver();
        int timeout = ConfigManager.getInt("explicitWaitSeconds", 10);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
    }

    protected void open(String path) {
        driver.get(ConfigManager.get("baseUrl") + path);
    }

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** For pages that are slow on purpose (e.g. a loading spinner): a longer, explicit timeout. */
    protected WebElement waitVisible(By locator, Duration timeout) {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Waits until exactly this many elements exist (0 is allowed). */
    protected void waitForCount(By locator, int expected) {
        wait.until(ExpectedConditions.numberOfElementsToBe(locator, expected));
    }

    protected int count(By locator) {
        return driver.findElements(locator).size();
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /**
     * For clicks that load a new page (form submit, link). Waits until the old page's
     * &lt;html&gt; element is gone, so the next lookup can never hit the previous page.
     */
    protected void clickAndWaitForNewPage(By locator) {
        WebElement oldPage = driver.findElement(By.tagName("html"));
        click(locator);
        wait.until(ExpectedConditions.stalenessOf(oldPage));
    }

    protected void type(By locator, String text) {
        WebElement element = waitVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected String textOf(By locator) {
        return waitVisible(locator).getText().trim();
    }

    protected boolean isDisplayed(By locator) {
        // One lookup: no second findElement that could fail if the page changes in between
        List<WebElement> found = driver.findElements(locator);
        return !found.isEmpty() && found.get(0).isDisplayed();
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }
}
