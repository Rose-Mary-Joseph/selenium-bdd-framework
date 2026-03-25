package com.automation.runners;

import org.testng.annotations.DataProvider;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;

/**
 * The entry point of the entire framework.
 * When you run "mvn test", Maven reads testng.xml → finds this class → 
 * Cucumber scans feature files → matches step definitions → runs tests.
 * 
 * This class does THREE things:
 * 1. @CucumberOptions — tells Cucumber WHERE to find things and HOW to report
 * 2. extends AbstractTestNGCucumberTests — bridges Cucumber with TestNG
 * 3. @DataProvider(parallel=true) — enables parallel scenario execution
 * 
 * You almost NEVER need to change this class once it's set up.
 * To control WHAT runs, use tags from the command line:
 *   mvn test -Dcucumber.filter.tags="@smoke"
 */
@CucumberOptions(
        // Where are the feature files?
        features = "src/test/resources/features",

        // Where are step definitions and hooks?
        // Cucumber scans these packages recursively
        glue = {"com.automation.stepdefinitions", "com.automation.hooks"},

        // Report plugins
        plugin = {
                "pretty",                                          // Colored console output
                "html:target/cucumber-reports/cucumber.html",      // HTML report
                "json:target/cucumber-reports/cucumber.json",      // JSON (for CI integrations)
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm" // Allure report
        },

        // Clean console output (no Unicode symbols)
        monochrome = true

        // tags = "@smoke"  ← uncomment to run only smoke tests from IDE
        // You can also pass tags via CLI: -Dcucumber.filter.tags="@smoke"
)
public class TestRunner extends AbstractTestNGCucumberTests {

    /**
     * This override is what enables PARALLEL execution.
     * 
     * Without this: scenarios run one by one (sequential).
     * With this: multiple scenarios run simultaneously.
     * 
     * HOW it works:
     * Cucumber converts each scenario into a row of test data.
     * TestNG's @DataProvider feeds each row to a separate thread.
     * Each thread gets its own browser (thanks to ThreadLocal in DriverFactory).
     * 
     * Thread count is controlled in testng.xml (data-provider-thread-count).
     */
    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}