package com.automation.pages;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import io.qameta.allure.Step;

/**
 * Page Object for https://www.saucedemo.com (Login page).
 * 
 * PAGE OBJECT MODEL (POM) PATTERN:
 * Each page of the application gets its own Java class.
 * - Locators are defined as fields using @FindBy
 * - Actions are defined as methods
 * - Tests NEVER touch locators directly — they only call methods
 * 
 * WHY? If the dev changes a button's ID from "login-btn" to "signin-btn",
 * you fix it in ONE place (this class), not in 50 test files.
 */
public class LoginPage extends BasePage {

    // ==================== LOCATORS ====================
    // @FindBy tells PageFactory: "find this element on the page"
    // These are connected to real elements when BasePage calls
    // PageFactory.initElements() in the constructor.

    @FindBy(id = "user-name")
    private WebElement usernameField;

    @FindBy(id = "password")
    private WebElement passwordField;

    @FindBy(id = "login-button")
    private WebElement loginButton;

    @FindBy(css = "[data-test='error']")
    private WebElement errorMessage;

    // ==================== ACTIONS ====================
    // @Step annotation = this method appears in the Allure report
    // with the parameter values filled in. Makes reports readable.

    @Step("Enter username: {username}")
    public LoginPage enterUsername(String username) {
        type(usernameField, username);  // type() comes from BasePage
        return this;  // Return 'this' enables method chaining
    }

    @Step("Enter password")
    public LoginPage enterPassword(String password) {
        type(passwordField, password);
        return this;
    }

    @Step("Click Login button")
    public void clickLogin() {
        click(loginButton);  // click() comes from BasePage
    }

    /**
     * Convenience method that combines all login steps.
     * Step definitions can call: loginPage.loginAs("user", "pass")
     * instead of three separate calls.
     */
    @Step("Login with credentials: {username}")
    public void loginAs(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    // ==================== VERIFICATIONS ====================
    // Pages expose "state" methods. Assertions stay in step definitions.

    @Step("Get error message text")
    public String getErrorMessage() {
        return getText(errorMessage);  // getText() comes from BasePage
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(errorMessage);  // isDisplayed() comes from BasePage
    }

    public boolean isLoginPageDisplayed() {
        return isDisplayed(loginButton);
    }
}