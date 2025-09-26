package utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Properties;

public final class ConfigReader {

    private static final Properties PROPS = new Properties();
    private static volatile boolean loaded = false;

    private ConfigReader() { }


    private static void loadIfNeeded() {
        if (loaded) return;
        synchronized (ConfigReader.class) {
            if (loaded) return;
            try (InputStream in = ConfigReader.class
                    .getClassLoader()
                    .getResourceAsStream("config/config.properties")) {
                if (in != null) {
                    PROPS.load(in);
                } else {
                    System.err.println(
                            "[ConfigReader] WARNING: config/config.properties not found on classpath.");
                }
                loaded = true;
            } catch (IOException e) {
                throw new RuntimeException("Failed to load config.properties", e);
            }
        }
    }

    /** Returns the raw value or null if missing. */
    public static String getValue(String key) {
        Objects.requireNonNull(key, "key");
        loadIfNeeded();
        return PROPS.getProperty(key);
    }

    /** Returns the value or the provided default if missing/blank. */
    public static String getOrDefault(String key, String defaultValue) {
        Objects.requireNonNull(key, "key");
        loadIfNeeded();
        String v = PROPS.getProperty(key);
        if (v == null || v.trim().isEmpty()) return defaultValue;
        return v.trim();
    }

    /** Returns the value or throws if missing/blank. */
    public static String getRequired(String key) {
        Objects.requireNonNull(key, "key");
        loadIfNeeded();
        String v = PROPS.getProperty(key);
        if (v == null || v.trim().isEmpty()) {
            throw new IllegalArgumentException("Config key '" + key + "' is missing/empty.");
        }
        return v.trim();
    }

    /** Optional: force reload (e.g., in a different test run). */
    public static void reload() {
        synchronized (ConfigReader.class) {
            PROPS.clear();
            loaded = false;
        }
        loadIfNeeded();
    }
}
