package com.automation.factory;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import com.automation.config.ConfigReader;

import io.github.bonigarcia.wdm.WebDriverManager;

/**
 * Thread-safe WebDriver factory using ThreadLocal.
 * 
 * WHY ThreadLocal?
 * When running tests in parallel, each thread needs its OWN browser.
 * Without ThreadLocal, all threads would share one browser = chaos.
 * ThreadLocal gives each thread a private copy of the WebDriver.
 * 
 * Think of it like lockers in a gym — everyone gets their own locker (browser),
 * and no one can accidentally use someone else's.
 */
public class DriverFactory {

    // Each thread stores its own WebDriver here
    private static final ThreadLocal<WebDriver> DRIVER_THREAD_LOCAL = new ThreadLocal<>();

    // Private constructor — this is a utility class, not meant to be instantiated
    private DriverFactory() {
    }

    /**
     * Creates a new browser instance for the current thread.
     * Reads browser type and headless setting from config.
     */
    public static void initDriver() {
        // Safety check — don't create a second browser if one already exists
        if (DRIVER_THREAD_LOCAL.get() != null) {
            return;
        }

        ConfigReader config = ConfigReader.getInstance();
        String browser = config.getBrowser().toLowerCase();
        boolean headless = config.isHeadless();

        WebDriver driver;

        switch (browser) {
            case "chrome" -> {
                WebDriverManager.chromedriver().setup();
                ChromeOptions options = new ChromeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
          

                options.addArguments("--no-sandbox");
                options.addArguments("--disable-dev-shm-usage");
                options.addArguments("--window-size=1920,1080");
                options.addArguments("--disable-notifications");
                options.addArguments("--disable-popup-blocking");
                options.addArguments("--disable-save-password-bubble");
                options.setExperimentalOption("excludeSwitches", 
                        java.util.List.of("enable-automation"));
                options.setExperimentalOption("prefs", java.util.Map.of(
                        "credentials_enable_service", false,
                        "profile.password_manager_enabled", false,
                        "profile.password_manager_leak_detection", false
                ));
                driver = new ChromeDriver(options);
            }
            case "firefox" -> {
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions options = new FirefoxOptions();
                if (headless) {
                    options.addArguments("--headless");
                }
                driver = new FirefoxDriver(options);
            }
            case "edge" -> {
                WebDriverManager.edgedriver().setup();
                EdgeOptions options = new EdgeOptions();
                if (headless) {
                    options.addArguments("--headless=new");
                }
                driver = new EdgeDriver(options);
            }
            default -> throw new IllegalArgumentException("Unsupported browser: " + browser);
        }

        // Apply timeouts from config
        driver.manage().timeouts()
                .implicitlyWait(Duration.ofSeconds(config.getImplicitWait()));
        driver.manage().timeouts()
                .pageLoadTimeout(Duration.ofSeconds(config.getPageLoadTimeout()));
        driver.manage().window().maximize();

        // Store this driver in the current thread's locker
        DRIVER_THREAD_LOCAL.set(driver);
    }

    /**
     * Returns the browser instance for the current thread.
     * Call this from anywhere — pages, steps, hooks — to get the driver.
     */
    public static WebDriver getDriver() {
        WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "Driver not initialised. Call DriverFactory.initDriver() first.");
        }
        return driver;
    }

    /**
     * Closes the browser and cleans up the ThreadLocal.
     * IMPORTANT: Always remove from ThreadLocal to prevent memory leaks.
     */
    public static void quitDriver() {
        WebDriver driver = DRIVER_THREAD_LOCAL.get();
        if (driver != null) {
            driver.quit();           // Close the browser
            DRIVER_THREAD_LOCAL.remove();  // Clean up the thread's locker
        }
    }
}