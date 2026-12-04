package com.vihini.qa.ui;

import com.vihini.qa.base.BaseTest;
import com.vihini.qa.pages.DropdownPage;
import org.testng.annotations.Test;

import java.util.List;

import static com.vihini.qa.data.TestDataFactory.DROPDOWN_OPTION_1;
import static com.vihini.qa.data.TestDataFactory.DROPDOWN_OPTION_2;
import static com.vihini.qa.data.TestDataFactory.DROPDOWN_PLACEHOLDER;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;

public class DropdownTests extends BaseTest {

    @Test(groups = {"smoke", "regression"},
          description = "Selecting an option makes it the single selected value")
    public void selectingAnOptionReplacesThePreviousSelection() {
        DropdownPage page = new DropdownPage().open();

        page.select(DROPDOWN_OPTION_1);
        assertEquals(page.selectedOption(), DROPDOWN_OPTION_1);

        page.select(DROPDOWN_OPTION_2);
        assertEquals(page.selectedOption(), DROPDOWN_OPTION_2, "Single-select: the new option replaces the old one");
    }

    @Test(groups = {"regression"},
          description = "Negative: the placeholder is shown by default but cannot be chosen")
    public void placeholderIsDefaultButDisabled() {
        DropdownPage page = new DropdownPage().open();

        assertEquals(page.options(), List.of(DROPDOWN_PLACEHOLDER, DROPDOWN_OPTION_1, DROPDOWN_OPTION_2));
        assertEquals(page.selectedOption(), DROPDOWN_PLACEHOLDER, "Placeholder should be selected on load");
        assertFalse(page.isOptionEnabled(DROPDOWN_PLACEHOLDER), "Placeholder must be disabled");
    }
}
