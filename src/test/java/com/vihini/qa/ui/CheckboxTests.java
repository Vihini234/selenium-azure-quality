package com.vihini.qa.ui;

import com.vihini.qa.base.BaseTest;
import com.vihini.qa.pages.CheckboxesPage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class CheckboxTests extends BaseTest {

    @Test(groups = {"smoke", "regression"},
          description = "Checking the unchecked box selects it and leaves the other box unchanged")
    public void checkingFirstBoxSelectsOnlyThatBox() {
        CheckboxesPage page = new CheckboxesPage().open();
        assertFalse(page.isChecked(1), "Precondition: box 1 starts unchecked");

        page.check(1);

        assertTrue(page.isChecked(1), "Box 1 should be checked");
        assertTrue(page.isChecked(2), "Box 2 must not change when box 1 is clicked");
    }

    @Test(groups = {"regression"},
          description = "Unchecking the pre-checked box clears it")
    public void uncheckingSecondBoxClearsIt() {
        CheckboxesPage page = new CheckboxesPage().open();
        assertTrue(page.isChecked(2), "Precondition: box 2 starts checked");

        page.uncheck(2);

        assertFalse(page.isChecked(2), "Box 2 should be unchecked");
        assertFalse(page.isChecked(1), "Box 1 must not change when box 2 is clicked");
    }
}
