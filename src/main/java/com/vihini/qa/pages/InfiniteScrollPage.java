package com.vihini.qa.pages;

import com.vihini.qa.config.ConfigManager;
import org.openqa.selenium.By;

/**
 * /infinite_scroll: after the page loads, the jscroll plugin fetches content with an
 * AJAX GET to /infinite_scroll/1. jscroll first appends a div.jscroll-added holding a
 * "Loading..." indicator (.jscroll-loading), then replaces the indicator with the response.
 * A real background API call with a visible loading state: ideal for slow-API tests.
 */
public class InfiniteScrollPage extends BasePage {

    private static final By CONTAINER = By.cssSelector("div.scroll");
    private static final By LOADING_INDICATOR = By.cssSelector("div.scroll .jscroll-loading");
    private static final By CHUNKS = By.cssSelector("div.scroll div.jscroll-added");
    private static final By LOADING_INDICATOR_IN_CHUNK = By.cssSelector(".jscroll-loading");

    public InfiniteScrollPage open() {
        open("/infinite_scroll");
        waitVisible(CONTAINER);
        return this;
    }

    /** The API the page calls for its first chunk of content. */
    public String firstChunkApiUrl() {
        return ConfigManager.get("baseUrl") + "/infinite_scroll/1";
    }

    public boolean isLoadingIndicatorShown() {
        return isDisplayed(LOADING_INDICATOR);
    }

    /**
     * Explicit wait until no request is in flight. jscroll may fetch a few more chunks
     * to fill the window, so this waits for the indicator to be gone, not just for chunk 1.
     */
    public InfiniteScrollPage waitUntilContentLoaded() {
        waitForCount(LOADING_INDICATOR, 0);
        return this;
    }

    /**
     * Chunks whose content has arrived. A pending chunk also has text ("Loading..."),
     * so "loaded" means: the indicator inside it is gone and API text replaced it.
     */
    public long loadedChunkCount() {
        return driver.findElements(CHUNKS).stream()
                .filter(chunk -> chunk.findElements(LOADING_INDICATOR_IN_CHUNK).isEmpty())
                .filter(chunk -> !chunk.getText().isBlank())
                .count();
    }
}
