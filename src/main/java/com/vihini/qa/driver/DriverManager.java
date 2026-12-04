package com.vihini.qa.driver;

import org.openqa.selenium.WebDriver;

import java.util.Optional;

/**
 * Holds one WebDriver per thread so tests can run in parallel
 * without sharing a browser session.
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() { }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("No WebDriver for this thread. Was BaseTest setUp() run?");
        }
        return driver;
    }

    /** For listeners: a failure may happen before a browser was created (e.g. Grid down). */
    public static Optional<WebDriver> getDriverIfPresent() {
        return Optional.ofNullable(DRIVER.get());
    }

    public static void setDriver(WebDriver driver) {
        DRIVER.set(driver);
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove(); // avoid leaking drivers between tests on pooled threads
            }
        }
    }
}
