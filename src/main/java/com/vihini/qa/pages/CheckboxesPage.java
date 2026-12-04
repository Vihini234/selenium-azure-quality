package com.vihini.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** /checkboxes: two checkboxes, the second one checked by default. Positions are 1-based. */
public class CheckboxesPage extends BasePage {

    private static final By ALL_CHECKBOXES = By.cssSelector("#checkboxes input[type='checkbox']");

    public CheckboxesPage open() {
        open("/checkboxes");
        waitVisible(ALL_CHECKBOXES);
        return this;
    }

    public boolean isChecked(int position) {
        return waitVisible(checkboxAt(position)).isSelected();
    }

    /** Idempotent: only clicks if needed, then waits for the new state. */
    public CheckboxesPage check(int position) {
        setChecked(position, true);
        return this;
    }

    public CheckboxesPage uncheck(int position) {
        setChecked(position, false);
        return this;
    }

    private void setChecked(int position, boolean checked) {
        By box = checkboxAt(position);
        if (isChecked(position) != checked) {
            click(box);
        }
        wait.until(ExpectedConditions.elementSelectionStateToBe(box, checked));
    }

    private By checkboxAt(int position) {
        return By.cssSelector("#checkboxes input[type='checkbox']:nth-of-type(" + position + ")");
    }
}
