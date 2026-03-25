@products @regression
Feature: Products Page Functionality
  As a logged-in user
  I want to browse and interact with products
  So that I can add items to my cart

  # Every product test needs a logged-in user first
  Background:
    Given I am on the login page
    When I login with username "standard_user" and password "secret_sauce"
    Then I should be redirected to the products page

  @cart
  Scenario: Add a single product to cart
    When I add "Sauce Labs Backpack" to the cart
    Then the cart badge should show 1 item

  @cart
  Scenario: Add multiple products to cart
    When I add "Sauce Labs Backpack" to the cart
    And I add "Sauce Labs Bike Light" to the cart
    Then the cart badge should show 2 items

  @cart
  Scenario: Remove a product from cart on products page
    When I add "Sauce Labs Backpack" to the cart
    And I remove "Sauce Labs Backpack" from the cart
    Then the cart badge should show 0 items

  @sort
  Scenario: Sort products by name Z to A
    When I sort products by "Name (Z to A)"
    Then the first product should be "Test.allTheThings() T-Shirt (Red)"

  @sort
  Scenario: Sort products by price low to high
    When I sort products by "Price (low to high)"
    Then the first product should be "Sauce Labs Onesie"

  @navigation
  Scenario: Navigate to cart from products page
    When I add "Sauce Labs Backpack" to the cart
    And I navigate to the cart
    Then I should see the cart page
    And the cart should contain "Sauce Labs Backpack"

  @logout
  Scenario: Logout from products page
    When I logout from the application
    Then I should be on the login page