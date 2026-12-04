package com.vihini.qa.inventory;

import com.vihini.qa.data.Credentials;
import com.vihini.qa.data.TestDataFactory;
import com.vihini.qa.pages.inventory.InventoryLoginPage;
import com.vihini.qa.pages.inventory.ProductListPage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class InventoryLoginTests extends InventoryBaseTest {

    @Test(groups = {"smoke", "regression"},
          description = "Inventory app: the test user can log in and out")
    public void testUserCanLogInAndOut() {
        Credentials user = TestDataFactory.validUser();

        ProductListPage products = loginAsTestUser();
        assertEquals(products.currentUser(), user.username(), "Header should show the logged-in user");

        InventoryLoginPage login = products.logout();
        assertTrue(login.flashMessage().contains("You have been logged out"),
                "Unexpected message after logout: " + login.flashMessage());
    }

    @Test(groups = {"regression"},
          description = "Inventory app negative: a wrong password is rejected")
    public void wrongPasswordIsRejected() {
        Credentials user = TestDataFactory.validUserWithWrongPassword();

        InventoryLoginPage login = new InventoryLoginPage().open()
                .loginExpectingError(user.username(), user.password());

        assertEquals(login.flashMessage(), "Invalid username or password");
    }
}
