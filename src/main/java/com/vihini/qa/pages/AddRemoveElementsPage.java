package com.vihini.qa.pages;

import org.openqa.selenium.By;

/** /add_remove_elements/: "Add Element" adds a Delete button; each Delete removes one. */
public class AddRemoveElementsPage extends BasePage {

    private static final By ADD_BUTTON = By.cssSelector("button[onclick='addElement()']");
    private static final By DELETE_BUTTONS = By.cssSelector("#elements button.added-manually");

    public AddRemoveElementsPage open() {
        open("/add_remove_elements/");
        waitVisible(ADD_BUTTON);
        return this;
    }

    /** Clicks Add n times and waits until n new buttons exist. */
    public AddRemoveElementsPage add(int n) {
        int expected = deleteButtonCount() + n;
        for (int i = 0; i < n; i++) {
            click(ADD_BUTTON);
        }
        waitForCount(DELETE_BUTTONS, expected);
        return this;
    }

    /** Clicks the first Delete button and waits until exactly one button is gone. */
    public AddRemoveElementsPage deleteOne() {
        int expected = deleteButtonCount() - 1;
        click(DELETE_BUTTONS);
        waitForCount(DELETE_BUTTONS, expected);
        return this;
    }

    public int deleteButtonCount() {
        return count(DELETE_BUTTONS);
    }
}
