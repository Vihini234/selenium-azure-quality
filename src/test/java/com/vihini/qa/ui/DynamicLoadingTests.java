package com.vihini.qa.ui;

import com.vihini.qa.base.BaseTest;
import com.vihini.qa.pages.DynamicLoadingPage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/** The classic explicit-wait scenario: the result appears ~5 s after clicking Start. */
public class DynamicLoadingTests extends BaseTest {

    private static final int HIDDEN_ELEMENT = 1;
    private static final int RENDERED_LATER = 2;
    private static final String EXPECTED_TEXT = "Hello World!";

    @Test(groups = {"smoke", "regression"},
          description = "A hidden element becomes visible after loading")
    public void hiddenElementIsShownAfterLoading() {
        String text = new DynamicLoadingPage().open(HIDDEN_ELEMENT)
                .start()
                .waitForFinishText();

        assertEquals(text, EXPECTED_TEXT);
    }

    @Test(groups = {"regression"},
          description = "An element that does not exist yet is added to the page after loading")
    public void renderedElementIsAddedAfterLoading() {
        DynamicLoadingPage page = new DynamicLoadingPage().open(RENDERED_LATER);
        assertFalse(page.isFinishTextInDom(), "Precondition: result is not in the DOM before Start");

        assertEquals(page.start().waitForFinishText(), EXPECTED_TEXT);
    }

    @Test(groups = {"regression"},
          description = "Negative: the result is in the DOM but not visible before Start is clicked")
    public void resultIsHiddenBeforeStart() {
        DynamicLoadingPage page = new DynamicLoadingPage().open(HIDDEN_ELEMENT);

        assertTrue(page.isFinishTextInDom(), "Example 1 keeps the result in the DOM");
        assertFalse(page.isFinishTextDisplayed(), "Result must stay hidden until Start is clicked");
    }
}
