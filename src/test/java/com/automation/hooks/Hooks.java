package com.automation.hooks;

import java.io.ByteArrayInputStream;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import com.automation.config.ConfigReader;
import com.automation.factory.DriverFactory;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;

/**
 * Cucumber Hooks — run automatically before/after EVERY scenario.
 * 
 * Think of these like setup/teardown in JUnit or TestNG:
 * - @Before → runs before each scenario starts
 * - @After  → runs after each scenario ends (pass OR fail)
 * 
 * WHY here and not in step definitions?
 * Because EVERY scenario needs a browser. Putting driver init
 * in hooks means step definitions stay clean — they don't need
 * to worry about browser setup at all.
 * 
 * The Scenario parameter is injected by Cucumber automatically.
 * It gives you the scenario name, status (pass/fail), and 
 * the ability to attach files (like screenshots) to the report.
 */
public class Hooks {

    /**
     * Runs BEFORE each scenario.
     * 1. Starts a new browser (via DriverFactory)
     * 2. Navigates to the base URL
     */
    @Before
    public void setUp(Scenario scenario) {
        System.out.println(">>> STARTING: " + scenario.getName());
        DriverFactory.initDriver();
        DriverFactory.getDriver().get(ConfigReader.getInstance().getBaseUrl());
    }

    /**
     * Runs AFTER each scenario.
     * 1. If failed → captures screenshot and attaches to Allure report
     * 2. Always → quits the browser and cleans up ThreadLocal
     * 
     * WHY screenshot on failure?
     * When a test fails in CI (headless mode), you can't see what happened.
     * The screenshot shows the exact state of the page at the moment of failure.
     * This saves HOURS of debugging.
     */
    @After
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed() && ConfigReader.getInstance().screenshotOnFailure()) {
                // Capture screenshot as byte array
                byte[] screenshot = ((TakesScreenshot) DriverFactory.getDriver())
                        .getScreenshotAs(OutputType.BYTES);

                // Attach to Cucumber report
                scenario.attach(screenshot, "image/png",
                        "Failure_" + scenario.getName());

                // Attach to Allure report
                Allure.addAttachment(
                        "Failure_" + scenario.getName(),
                        "image/png",
                        new ByteArrayInputStream(screenshot),
                        ".png"
                );

                System.out.println(">>> FAILED: " + scenario.getName()
                        + " — screenshot captured");
            } else {
                System.out.println(">>> PASSED: " + scenario.getName());
            }
        } finally {
            // ALWAYS quit the browser, even if screenshot capture fails.
            // finally block guarantees this runs no matter what.
            DriverFactory.quitDriver();
        }
    }
}