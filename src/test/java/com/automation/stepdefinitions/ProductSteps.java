package com.automation.stepdefinitions;

import org.testng.Assert;

import com.automation.pages.CartPage;
import com.automation.pages.ProductsPage;

import io.cucumber.java.en.And;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * Step definitions for products.feature.
 * 
 * NOTE: @And is just an alias for @When/@Then — Cucumber doesn't
 * actually distinguish between them. We use @And for readability
 * when a step follows another step of the same type.
 * 
 * IMPORTANT: Step definitions are SHARED across all feature files.
 * "I should be redirected to the products page" is defined here
 * but used in login.feature too. Cucumber finds it automatically.
 * This means: never duplicate step definitions across classes.
 */
public class ProductSteps {

    private final ProductsPage productsPage = new ProductsPage();
    private final CartPage cartPage = new CartPage();

    @Then("I should be redirected to the products page")
    public void iShouldBeRedirectedToProductsPage() {
        Assert.assertTrue(productsPage.isProductsPageDisplayed(),
                "Products page is not displayed");
    }

    @When("I add {string} to the cart")
    public void iAddProductToCart(String productName) {
        productsPage.addProductToCart(productName);
    }

    @And("I remove {string} from the cart")
    public void iRemoveProductFromCart(String productName) {
        productsPage.removeProductFromCart(productName);
    }

    /**
     * {int} captures a number from the Gherkin step.
     * "the cart badge should show 2 items" → expectedCount = 2
     * 
     * The (s) in "item(s)" is a Cucumber optional text.
     * It matches both "1 item" and "2 items".
     */
    @Then("the cart badge should show {int} item(s)")
    public void theCartBadgeShouldShow(int expectedCount) {
        Assert.assertEquals(productsPage.getCartItemCount(), expectedCount,
                "Cart badge count mismatch");
    }

    @When("I sort products by {string}")
    public void iSortProductsBy(String sortOption) {
        productsPage.sortBy(sortOption);
    }

    @Then("the first product should be {string}")
    public void theFirstProductShouldBe(String expectedName) {
        String actualFirst = productsPage.getAllProductNames().get(0);
        Assert.assertEquals(actualFirst, expectedName,
                "First product name mismatch after sort");
    }

    @When("I navigate to the cart")
    public void iNavigateToTheCart() {
        productsPage.goToCart();
    }

    @Then("I should see the cart page")
    public void iShouldSeeTheCartPage() {
        Assert.assertTrue(cartPage.isCartPageDisplayed(),
                "Cart page is not displayed");
    }

    @And("the cart should contain {string}")
    public void theCartShouldContain(String itemName) {
        Assert.assertTrue(cartPage.getCartItemNames().contains(itemName),
                "Cart does not contain: " + itemName);
    }

    @When("I logout from the application")
    public void iLogoutFromTheApplication() {
        productsPage.logout();
    }
}
