package com.automation.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Singleton class that loads config.properties once
 * and provides typed getter methods.
 * 
 * Why Singleton? We only need ONE instance reading the same config file.
 * Creating multiple instances would be wasteful.
 */
public class ConfigReader {

    private static ConfigReader instance;
    private final Properties properties;

    // Private constructor — no one can do "new ConfigReader()" from outside
    private ConfigReader() {
        properties = new Properties();
        try (FileInputStream fis = new FileInputStream(
                "src/test/resources/config/config.properties")) {
            properties.load(fis);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config.properties: " + e.getMessage());
        }
    }

    // Only way to get the instance — creates it once, reuses after that
    public static synchronized ConfigReader getInstance() {
        if (instance == null) {
            instance = new ConfigReader();
        }
        return instance;
    }

    /**
     * Generic getter. Checks system properties first (for CLI overrides),
     * then falls back to config file.
     * 
     * This means you can override any config from the command line:
     *   mvn test -Dbrowser=firefox
     * and it takes priority over what's in the file.
     */
    public String get(String key) {
        String systemProp = System.getProperty(key);
        return systemProp != null ? systemProp : properties.getProperty(key);
    }

    // Typed convenience methods
    public String getBrowser()        { return get("browser"); }
    public boolean isHeadless()       { return Boolean.parseBoolean(get("headless")); }
    public String getBaseUrl()        { return get("base.url"); }
    public int getImplicitWait()      { return Integer.parseInt(get("implicit.wait")); }
    public int getExplicitWait()      { return Integer.parseInt(get("explicit.wait")); }
    public int getPageLoadTimeout()   { return Integer.parseInt(get("page.load.timeout")); }
    public boolean screenshotOnFailure() { return Boolean.parseBoolean(get("screenshot.on.failure")); }
}