package com.circulink.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Thread-safe Singleton (Double-Checked Locking) reading circulink.properties
 * via java.util.Properties.
 */
public final class PropertiesConfigLoader {

    private static volatile PropertiesConfigLoader instance;
    private final Properties properties = new Properties();

    private PropertiesConfigLoader() {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("circulink.properties")) {
            if (is != null) {
                properties.load(is);
            }
        } catch (IOException ignored) {
            // Fall back to default constants if optional properties file is absent
        }
    }

    public static PropertiesConfigLoader getInstance() {
        if (instance == null) {
            synchronized (PropertiesConfigLoader.class) {
                if (instance == null) {
                    instance = new PropertiesConfigLoader();
                }
            }
        }
        return instance;
    }

    public String getString(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public double getDouble(String key, double defaultValue) {
        String val = properties.getProperty(key);
        if (val == null || val.isBlank()) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(val.trim());
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }
}
