package com.vihini.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** /dropdown: a single-select list with a disabled placeholder option. */
public class DropdownPage extends BasePage {

    private static final By DROPDOWN = By.id("dropdown");

    public DropdownPage open() {
        open("/dropdown");
        waitVisible(DROPDOWN);
        return this;
    }

    public DropdownPage select(String visibleText) {
        dropdown().selectByVisibleText(visibleText);
        return this;
    }

    public String selectedOption() {
        return dropdown().getFirstSelectedOption().getText().trim();
    }

    public List<String> options() {
        return dropdown().getOptions().stream().map(o -> o.getText().trim()).toList();
    }

    public boolean isOptionEnabled(String visibleText) {
        return dropdown().getOptions().stream()
                .filter(o -> o.getText().trim().equals(visibleText))
                .findFirst()
                .map(WebElement::isEnabled)
                .orElseThrow(() -> new IllegalArgumentException("No option: " + visibleText));
    }

    private Select dropdown() {
        return new Select(waitVisible(DROPDOWN));
    }
}
