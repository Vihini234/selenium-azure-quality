package com.vihini.qa.base;

import com.vihini.qa.driver.BrowserConsole;
import com.vihini.qa.driver.DriverFactory;
import com.vihini.qa.driver.DriverManager;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

/**
 * Starts a fresh browser before each test method and closes it after,
 * on the test's own thread, so parallel tests never share a session.
 * Console capture (BiDi) starts with the browser, so FailureCollector
 * can attach the console log to any failure.
 */
public abstract class BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        WebDriver driver = DriverFactory.createDriver();
        DriverManager.setDriver(driver);
        BrowserConsole.attach(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        BrowserConsole.detach();
        DriverManager.quitDriver();
    }
}
