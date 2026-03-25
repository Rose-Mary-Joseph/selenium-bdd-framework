package com.automation.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.automation.config.ConfigReader;
import com.automation.factory.DriverFactory;

/**
 * Base class for all Page Objects.
 * 
 * WHY a BasePage?
 * Every page needs to click, type, wait for elements, etc.
 * Instead of writing the same wait + click logic in LoginPage, 
 * ProductsPage, CartPage... we write it ONCE here.
 * All pages extend BasePage and inherit these methods.
 * 
 * This is the DRY principle — Don't Repeat Yourself.
 */
public abstract class BasePage {

    protected final WebDriverWait wait;

    protected BasePage() {
        // PageFactory.initElements scans the class for @FindBy annotations
        // and connects them to actual web elements
        PageFactory.initElements(DriverFactory.getDriver(), this);

        int timeout = ConfigReader.getInstance().getExplicitWait();
        this.wait = new WebDriverWait(DriverFactory.getDriver(), Duration.ofSeconds(timeout));
    }

    protected WebDriver getDriver() {
        return DriverFactory.getDriver();
    }

    // ==================== WAIT METHODS ====================
    // These wrap raw Selenium waits into clean, reusable methods.
    // Instead of writing the full ExpectedConditions chain every time,
    // child pages just call waitForVisibility(element).

    protected WebElement waitForVisibility(WebElement element) {
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    protected WebElement waitForClickable(WebElement element) {
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    protected WebElement waitForPresence(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    // ==================== ACTION METHODS ====================

    /**
     * Waits for element to be clickable, then clicks.
     * Better than raw element.click() because it won't fail 
     * if the element is still loading.
     */
    protected void click(WebElement element) {
        waitForClickable(element).click();
    }

    /**
     * Clears the field first (important!), then types.
     * Without clear(), text appends to whatever was already there.
     */
    protected void type(WebElement element, String text) {
        WebElement el = waitForVisibility(element);
        el.clear();
        el.sendKeys(text);
    }

    /**
     * Gets trimmed text. trim() removes leading/trailing whitespace
     * that often causes assertion failures.
     */
    protected String getText(WebElement element) {
        return waitForVisibility(element).getText().trim();
    }

    /**
     * Safe isDisplayed check — returns false instead of throwing
     * an exception if element doesn't exist.
     */
    protected boolean isDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    // ==================== DROPDOWN ====================

    protected void selectByVisibleText(WebElement dropdown, String text) {
        new Select(waitForVisibility(dropdown)).selectByVisibleText(text);
    }

    // ==================== JAVASCRIPT HELPERS ====================
    // Sometimes regular click doesn't work (element hidden behind another,
    // or intercepted by an overlay). JS click bypasses that.

    protected void jsClick(WebElement element) {
        ((JavascriptExecutor) getDriver())
                .executeScript("arguments[0].click();", element);
    }

    protected void jsScrollIntoView(WebElement element) {
        ((JavascriptExecutor) getDriver())
                .executeScript("arguments[0].scrollIntoView({block:'center'});", element);
    }

    // ==================== PAGE INFO ====================

    protected String getPageTitle() {
        return getDriver().getTitle();
    }

    protected String getCurrentUrl() {
        return getDriver().getCurrentUrl();
    }
}