package com.vihini.qa.ui;

import com.vihini.qa.base.BaseTest;
import com.vihini.qa.data.Credentials;
import com.vihini.qa.data.TestDataFactory;
import com.vihini.qa.pages.LoginPage;
import com.vihini.qa.pages.SecureAreaPage;
import org.testng.annotations.Test;

import static org.testng.Assert.assertTrue;

/** Login and logout on the practice site. Test data comes from TestDataFactory. */
public class LoginTests extends BaseTest {

    @Test(groups = {"smoke", "regression"},
          description = "Valid credentials open the secure area")
    public void validLoginOpensSecureArea() {
        Credentials user = TestDataFactory.validUser();
        SecureAreaPage secure = new LoginPage().open().loginAs(user.username(), user.password());

        assertTrue(secure.flashMessage().contains("You logged into a secure area!"),
                "Unexpected flash message: " + secure.flashMessage());
        assertTrue(secure.currentUrl().endsWith("/secure"),
                "Expected /secure but was " + secure.currentUrl());
    }

    @Test(groups = {"regression"},
          description = "Wrong password shows a password error")
    public void wrongPasswordShowsError() {
        Credentials user = TestDataFactory.validUserWithWrongPassword();
        LoginPage login = new LoginPage().open().loginExpectingError(user.username(), user.password());

        assertTrue(login.flashMessage().contains("Your password is invalid!"),
                "Unexpected flash message: " + login.flashMessage());
    }

    @Test(groups = {"regression"},
          description = "Unknown username shows a username error")
    public void unknownUsernameShowsError() {
        Credentials user = TestDataFactory.unknownUserWithValidPassword();
        LoginPage login = new LoginPage().open().loginExpectingError(user.username(), user.password());

        assertTrue(login.flashMessage().contains("Your username is invalid!"),
                "Unexpected flash message: " + login.flashMessage());
    }

    @Test(groups = {"regression"},
          description = "Empty fields do not log the user in")
    public void emptyFieldsAreRejected() {
        Credentials blank = TestDataFactory.blankCredentials();
        LoginPage login = new LoginPage().open().loginExpectingError(blank.username(), blank.password());

        assertTrue(login.flashMessage().contains("Your username is invalid!"),
                "Unexpected flash message: " + login.flashMessage());
        assertTrue(login.isLoaded(), "Login form should still be shown");
    }

    @Test(groups = {"smoke", "regression"},
          description = "Logout returns to the login page")
    public void logoutReturnsToLogin() {
        Credentials user = TestDataFactory.validUser();
        LoginPage login = new LoginPage().open()
                .loginAs(user.username(), user.password())
                .logout();

        assertTrue(login.flashMessage().contains("You logged out of the secure area!"),
                "Unexpected flash message: " + login.flashMessage());
        assertTrue(login.isLoaded(), "Login form should be shown after logout");
    }
}
