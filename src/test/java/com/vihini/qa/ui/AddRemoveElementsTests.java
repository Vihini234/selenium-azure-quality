package com.vihini.qa.ui;

import com.vihini.qa.base.BaseTest;
import com.vihini.qa.data.TestDataFactory;
import com.vihini.qa.pages.AddRemoveElementsPage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;

public class AddRemoveElementsTests extends BaseTest {

    @Test(groups = {"smoke", "regression"},
          description = "Each click on Add Element adds exactly one Delete button")
    public void addingElementsAddsOneDeleteButtonEach() {
        int toAdd = TestDataFactory.elementsToAdd();
        AddRemoveElementsPage page = new AddRemoveElementsPage().open();
        assertEquals(page.deleteButtonCount(), 0, "Precondition: a fresh page has no Delete buttons");

        page.add(toAdd);

        assertEquals(page.deleteButtonCount(), toAdd, "Added " + toAdd + " elements");
    }

    @Test(groups = {"regression"},
          description = "Each Delete removes exactly one element, down to none")
    public void deletingRemovesExactlyOneElement() {
        AddRemoveElementsPage page = new AddRemoveElementsPage().open().add(3);

        page.deleteOne();
        assertEquals(page.deleteButtonCount(), 2);

        page.deleteOne().deleteOne();
        assertEquals(page.deleteButtonCount(), 0, "All elements should be gone");
    }
}
