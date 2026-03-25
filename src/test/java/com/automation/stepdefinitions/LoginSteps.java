package com.automation.stepdefinitions;

import org.testng.Assert;

import com.automation.pages.LoginPage;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * Step definitions for login.feature.
 * 
 * HOW THE MAPPING WORKS:
 * Feature file says:  When I login with username "standard_user" and password "secret_sauce"
 * Cucumber scans all step definition classes for a matching annotation.
 * It finds:  @When("I login with username {string} and password {string}")
 * Then calls that method with "standard_user" and "secret_sauce" as arguments.
 * 
 * {string} is a Cucumber Expression — it captures quoted text and passes it
 * as a Java String parameter. {int} would capture numbers.
 */
public class LoginSteps {

    // Create page object instance — we'll use this across all steps in this class
    private final LoginPage loginPage = new LoginPage();

    @Given("I am on the login page")
    public void iAmOnTheLoginPage() {
        // Assert is from TestNG — fails the test with a message if condition is false
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "Login page is not displayed");
    }

    @When("I login with username {string} and password {string}")
    public void iLoginWithCredentials(String username, String password) {
        // Step definition calls the page object method — no Selenium code here
        loginPage.loginAs(username, password);
    }

    @Then("I should see error message {string}")
    public void iShouldSeeErrorMessage(String expectedError) {
        Assert.assertTrue(loginPage.isErrorDisplayed(),
                "Error message is not displayed");
        Assert.assertEquals(loginPage.getErrorMessage(), expectedError);
    }

    @Then("I should be on the login page")
    public void iShouldBeOnTheLoginPage() {
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "Login page is not displayed after logout");
    }
}