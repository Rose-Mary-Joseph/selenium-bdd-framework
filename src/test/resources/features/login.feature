@login @smoke
Feature: Login Functionality
  As a user of SauceDemo
  I want to be able to login with valid credentials
  So that I can access the products page

  # Background runs BEFORE every scenario in this file.
  # Since every test starts from the login page, we put it here
  # instead of repeating it in each scenario.
  Background:
    Given I am on the login page

  # ---- HAPPY PATH ----
  @positive
  Scenario: Successful login with standard user
    When I login with username "standard_user" and password "secret_sauce"
    Then I should be redirected to the products page

  # ---- NEGATIVE SCENARIOS ----
  @negative
  Scenario: Login with locked out user
    When I login with username "locked_out_user" and password "secret_sauce"
    Then I should see error message "Epic sadface: Sorry, this user has been locked out."

  @negative
  Scenario: Login with invalid credentials
    When I login with username "invalid_user" and password "wrong_password"
    Then I should see error message "Epic sadface: Username and password do not match any user in this service"

  # Scenario Outline = same test with DIFFERENT data.
  # Cucumber runs this scenario ONCE for each row in the Examples table.
  # Much cleaner than writing 3 separate scenarios.
  @negative
  Scenario Outline: Login with missing credentials
    When I login with username "<username>" and password "<password>"
    Then I should see error message "<error>"

    Examples:
      | username      | password     | error                                  |
      |               | secret_sauce | Epic sadface: Username is required     |
      | standard_user |              | Epic sadface: Password is required     |
      |               |              | Epic sadface: Username is required     |