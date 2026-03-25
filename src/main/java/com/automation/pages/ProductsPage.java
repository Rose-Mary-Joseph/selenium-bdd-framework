package com.automation.pages;

import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import io.qameta.allure.Step;

/**
 * Page Object for the Products/Inventory page.
 * URL: https://www.saucedemo.com/inventory.html
 * 
 * This page demonstrates:
 * - Handling a LIST of elements (@FindBy on List<WebElement>)
 * - Dynamic element interaction (finding a button INSIDE a specific product)
 * - Java Streams for extracting data from multiple elements
 */
public class ProductsPage extends BasePage {

    @FindBy(className = "title")
    private WebElement pageTitle;

    // This finds ALL product cards on the page — returns a List, not a single element
    @FindBy(className = "inventory_item")
    private List<WebElement> productItems;

    @FindBy(className = "product_sort_container")
    private WebElement sortDropdown;

    // Cart badge shows the number of items (only visible when cart has items)
    @FindBy(className = "shopping_cart_badge")
    private WebElement cartBadge;

    @FindBy(className = "shopping_cart_link")
    private WebElement cartLink;

    @FindBy(id = "react-burger-menu-btn")
    private WebElement hamburgerMenu;

    @FindBy(id = "logout_sidebar_link")
    private WebElement logoutLink;

    // ==================== VERIFICATIONS ====================

    @Step("Verify Products page is displayed")
    public boolean isProductsPageDisplayed() {
        return getText(pageTitle).equalsIgnoreCase("Products");
    }

    @Step("Get product count")
    public int getProductCount() {
        return productItems.size();
    }

    /**
     * Extracts all product names using Java Streams.
     * 
     * What's happening:
     * 1. productItems is a List of product card elements
     * 2. .stream() converts it to a Stream for functional processing
     * 3. .map() transforms each card → finds the name element inside → gets its text
     * 4. .collect() gathers all names into a List<String>
     * 
     * Without streams, you'd need a for-loop and a temporary list.
     */
    @Step("Get all product names")
    public List<String> getAllProductNames() {
        return productItems.stream()
                .map(item -> item.findElement(By.className("inventory_item_name")).getText())
                .collect(Collectors.toList());
    }

    // ==================== CART ACTIONS ====================

    /**
     * Adds a specific product by name.
     * 
     * WHY loop through items?
     * Each product card has an "Add to cart" button, but they're all
     * similar buttons. We need to find the card that contains our product
     * name, THEN click the button inside THAT specific card.
     * 
     * This is a common real-world pattern — interacting with one row
     * in a table/list based on its content.
     */
    @Step("Add product to cart: {productName}")
    public ProductsPage addProductToCart(String productName) {
        for (WebElement item : productItems) {
            String name = item.findElement(By.className("inventory_item_name")).getText();
            if (name.equalsIgnoreCase(productName)) {
                item.findElement(By.cssSelector("button[id^='add-to-cart']")).click();
                return this;
            }
        }
        throw new IllegalArgumentException("Product not found: " + productName);
    }

    @Step("Remove product from cart: {productName}")
    public ProductsPage removeProductFromCart(String productName) {
        for (WebElement item : productItems) {
            String name = item.findElement(By.className("inventory_item_name")).getText();
            if (name.equalsIgnoreCase(productName)) {
                item.findElement(By.cssSelector("button[id^='remove']")).click();
                return this;
            }
        }
        throw new IllegalArgumentException("Product not found: " + productName);
    }

    /**
     * Gets cart count from the badge.
     * Wrapped in try-catch because the badge element DISAPPEARS
     * when cart is empty — it doesn't show "0", it simply doesn't exist.
     */
    @Step("Get cart item count")
    public int getCartItemCount() {
        try {
            return Integer.parseInt(cartBadge.getText());
        } catch (Exception e) {
            return 0;
        }
    }

    // ==================== SORT & NAVIGATION ====================

    @Step("Sort products by: {option}")
    public ProductsPage sortBy(String option) {
        selectByVisibleText(sortDropdown, option);  // From BasePage
        return this;
    }

    @Step("Navigate to cart")
    public void goToCart() {
        click(cartLink);
    }

    /**
     * Logout requires two clicks — hamburger menu, then logout link.
     * We need waitForClickable on the logout link because the menu
     * has a slide-in animation. Without the wait, Selenium clicks
     * before the link is visible = test fails.
     */
   @Step("Logout from application")
public void logout() {
    click(hamburgerMenu);
    // Wait extra time for the sidebar animation to complete
    try {
        Thread.sleep(500);
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
    waitForClickable(logoutLink);
    click(logoutLink);
}
}