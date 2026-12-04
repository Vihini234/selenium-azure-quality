package com.vihini.qa.driver;

import com.vihini.qa.config.ConfigManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

/**
 * Creates a browser for the chosen execution mode:
 *   -Dexecution=local (default)  -> Chrome on this machine (Selenium Manager downloads the driver)
 *   -Dexecution=grid -DgridUrl=  -> RemoteWebDriver on a Selenium Grid (local Docker or Azure)
 */
public final class DriverFactory {

    private DriverFactory() { }

    public static WebDriver createDriver() {
        String execution = ConfigManager.get("execution", "local");
        ChromeOptions options = chromeOptions();

        WebDriver driver;
        if ("grid".equalsIgnoreCase(execution)) {
            String gridUrl = ConfigManager.get("gridUrl");
            try {
                driver = new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException("Invalid gridUrl: " + gridUrl, e);
            }
        } else {
            driver = new ChromeDriver(options);
        }

        // Explicit waits only: keep the implicit wait at zero so the two never mix.
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        return driver;
    }

    private static ChromeOptions chromeOptions() {
        ChromeOptions options = new ChromeOptions();
        if (ConfigManager.getBoolean("headless", false)) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1920,1080");
        options.addArguments("--disable-dev-shm-usage");
        // WebDriver BiDi: a W3C standard two-way channel (console logs, network interception).
        // Unlike raw CDP it does not depend on the exact Chrome version. Turn off with -Dbidi=false.
        if (ConfigManager.getBoolean("bidi", true)) {
            options.enableBiDi();
        }
        return options;
    }
}
