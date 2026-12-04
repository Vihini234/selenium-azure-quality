package com.vihini.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Loads settings for the chosen environment.
 * Order of priority: -D system property > environment variable > config-{env}.properties.
 * Secrets (passwords) must come from environment variables only, never from properties files.
 */
public final class ConfigManager {

    private static final Properties PROPS = new Properties();

    static {
        String env = valueOrDefault(System.getProperty("env"), "local");
        String file = "config-" + env + ".properties";
        try (InputStream in = ConfigManager.class.getClassLoader().getResourceAsStream(file)) {
            if (in == null) {
                throw new IllegalStateException("Missing config file on classpath: " + file);
            }
            PROPS.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read " + file, e);
        }
    }

    private ConfigManager() { }

    public static String get(String key) {
        String fromSystem = System.getProperty(key);
        if (isSet(fromSystem)) return fromSystem;

        String fromEnv = System.getenv(toEnvName(key));
        if (isSet(fromEnv)) return fromEnv;

        String fromFile = PROPS.getProperty(key);
        if (isSet(fromFile)) return fromFile;

        throw new IllegalStateException("No value for config key: " + key);
    }

    public static String get(String key, String defaultValue) {
        try {
            return get(key);
        } catch (IllegalStateException e) {
            return defaultValue;
        }
    }

    public static int getInt(String key, int defaultValue) {
        return Integer.parseInt(get(key, String.valueOf(defaultValue)));
    }

    public static boolean getBoolean(String key, boolean defaultValue) {
        return Boolean.parseBoolean(get(key, String.valueOf(defaultValue)));
    }

    /**
     * Maps a config key to its environment variable name:
     * testUserPassword -> TEST_USER_PASSWORD, gridUrl -> GRID_URL, db.url -> DB_URL.
     */
    static String toEnvName(String key) {
        return key.replaceAll("([a-z0-9])([A-Z])", "$1_$2")
                  .replace('.', '_')
                  .toUpperCase();
    }

    private static boolean isSet(String value) {
        // Maven passes "${env}" literally when a -D flag is not given
        return value != null && !value.isBlank() && !value.startsWith("${");
    }

    private static String valueOrDefault(String value, String fallback) {
        return isSet(value) ? value : fallback;
    }
}
