package com.automation.pages;

import java.util.List;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import io.qameta.allure.Step;

/**
 * Page Object for the Cart page.
 * URL: https://www.saucedemo.com/cart.html
 * 
 * This is a simpler page — good to see that not every page object
 * needs to be complex. Keep it minimal, only add methods you actually need.
 */
public class CartPage extends BasePage {

    @FindBy(className = "title")
    private WebElement pageTitle;

    @FindBy(className = "cart_item")
    private List<WebElement> cartItems;

    @FindBy(id = "checkout")
    private WebElement checkoutButton;

    @FindBy(id = "continue-shopping")
    private WebElement continueShoppingButton;

    // ==================== VERIFICATIONS ====================

    @Step("Verify Cart page is displayed")
    public boolean isCartPageDisplayed() {
        return getText(pageTitle).equalsIgnoreCase("Your Cart");
    }

    @Step("Get cart item count")
    public int getCartItemCount() {
        return cartItems.size();
    }

    /**
     * Same stream pattern as ProductsPage.
     * Once you learn it, you'll use it everywhere.
     */
    @Step("Get all item names in cart")
    public List<String> getCartItemNames() {
        return cartItems.stream()
                .map(item -> item.findElement(By.className("inventory_item_name")).getText())
                .collect(Collectors.toList());
    }

    @Step("Remove item from cart: {itemName}")
    public CartPage removeItem(String itemName) {
        for (WebElement item : cartItems) {
            String name = item.findElement(By.className("inventory_item_name")).getText();
            if (name.equalsIgnoreCase(itemName)) {
                item.findElement(By.cssSelector("button[id^='remove']")).click();
                return this;
            }
        }
        throw new IllegalArgumentException("Item not found in cart: " + itemName);
    }

    // ==================== NAVIGATION ====================

    @Step("Proceed to checkout")
    public void checkout() {
        click(checkoutButton);
    }

    @Step("Continue shopping")
    public void continueShopping() {
        click(continueShoppingButton);
    }
}