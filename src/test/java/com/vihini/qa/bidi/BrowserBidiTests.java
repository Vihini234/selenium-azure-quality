package com.vihini.qa.bidi;

import com.vihini.qa.base.BaseTest;
import com.vihini.qa.driver.BrowserConsole;
import com.vihini.qa.driver.DriverManager;
import com.vihini.qa.driver.SlowNetwork;
import com.vihini.qa.pages.InfiniteScrollPage;
import com.vihini.qa.pages.JavaScriptErrorPage;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/**
 * Selenium 4 WebDriver BiDi: things classic WebDriver cannot do.
 * Classic WebDriver only sends commands; BiDi also lets the browser push events to us.
 */
public class BrowserBidiTests extends BaseTest {

    private static final Duration EVENT_TIMEOUT = Duration.ofSeconds(5);
    private static final Duration SLOW_API_DELAY = Duration.ofMillis(2500);

    @Test(groups = {"smoke", "regression"},
          description = "BiDi: a JavaScript error thrown on page load is captured")
    public void javaScriptErrorOnPageLoadIsCaptured() {
        new JavaScriptErrorPage().open();

        List<String> errors = BrowserConsole.waitForJavaScriptErrors(EVENT_TIMEOUT);

        assertEquals(errors.size(), 1, "Exactly one JS error expected, got: " + errors);
        assertTrue(errors.get(0).contains("Cannot read properties of undefined"),
                "Unexpected JS error: " + errors.get(0));
    }

    /*
     * Why an AJAX call and not the login form? A form POST is a page navigation:
     * ChromeDriver's click() waits for it, and BiDi commands for the same session
     * queue behind that click, so our "continue" could never be sent (deadlock).
     * A background API call does not block WebDriver commands.
     */
    @Test(groups = {"regression"},
          description = "BiDi: with a slow content API the page shows a loading state, then the content")
    public void pageShowsLoadingStateWhileApiIsSlow() {
        InfiniteScrollPage page = new InfiniteScrollPage();

        // Install the delay before opening the page: the API is called right after load.
        try (SlowNetwork slow = SlowNetwork.delay(DriverManager.getDriver(), page.firstChunkApiUrl(), SLOW_API_DELAY)) {
            long start = System.nanoTime();
            page.open();

            assertTrue(page.isLoadingIndicatorShown(), "A loading indicator should show while the API is pending");
            assertEquals(page.loadedChunkCount(), 0L, "No content should be shown before the API answers");

            page.waitUntilContentLoaded();
            Duration took = Duration.ofNanos(System.nanoTime() - start);

            assertEquals(slow.delayedRequestCount(), 1, "The content API should have been delayed exactly once");
            assertTrue(took.compareTo(SLOW_API_DELAY) >= 0,
                    "Content arrived after " + took.toMillis() + " ms; the "
                            + SLOW_API_DELAY.toMillis() + " ms delay was not applied");
            assertTrue(page.loadedChunkCount() >= 1, "Content should be rendered after the slow response");
        }
    }
}
