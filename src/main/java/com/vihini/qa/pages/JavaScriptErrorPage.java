package com.vihini.qa.pages;

import org.openqa.selenium.By;

/** /javascript_error: its body onload handler throws a TypeError on purpose. */
public class JavaScriptErrorPage extends BasePage {

    private static final By BODY_TEXT = By.cssSelector("body p");

    public JavaScriptErrorPage open() {
        open("/javascript_error");
        waitVisible(BODY_TEXT);
        return this;
    }
}
