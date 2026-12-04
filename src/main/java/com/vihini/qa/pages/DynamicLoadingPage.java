package com.vihini.qa.pages;

import org.openqa.selenium.By;

import java.time.Duration;

/**
 * /dynamic_loading/{1|2}: click Start, a spinner runs for about 5 seconds, then "Hello World!".
 *   Example 1: the result is already in the DOM but hidden.
 *   Example 2: the result is added to the DOM only after loading.
 */
public class DynamicLoadingPage extends BasePage {

    private static final By START_BUTTON = By.cssSelector("#start button");
    private static final By FINISH_TEXT = By.cssSelector("#finish h4");
    /** The site's spinner takes ~5 s by design; allow 3x that so a slow Grid does not cause flakes. */
    private static final Duration LOADING_TIMEOUT = Duration.ofSeconds(15);

    public DynamicLoadingPage open(int example) {
        open("/dynamic_loading/" + example);
        waitVisible(START_BUTTON);
        return this;
    }

    public DynamicLoadingPage start() {
        click(START_BUTTON);
        return this;
    }

    public String waitForFinishText() {
        return waitVisible(FINISH_TEXT, LOADING_TIMEOUT).getText().trim();
    }

    public boolean isFinishTextInDom() {
        return count(FINISH_TEXT) > 0;
    }

    public boolean isFinishTextDisplayed() {
        return isDisplayed(FINISH_TEXT);
    }
}
