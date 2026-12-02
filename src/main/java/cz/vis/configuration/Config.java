package cz.vis.configuration;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Config {

    private static final Properties properties = new Properties();

    private Config() {
    }

    static {
        try (FileInputStream input =
                     new FileInputStream("config/application.properties")) {

            properties.load(input);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Unable to load configuration file.", e
            );
        }
    }

    public static String get(String key) {

        String value = properties.getProperty(key);

        if (value == null) {
            throw new IllegalArgumentException(
                    "Configuration value not found: " + key
            );
        }

        return value;
    }
}