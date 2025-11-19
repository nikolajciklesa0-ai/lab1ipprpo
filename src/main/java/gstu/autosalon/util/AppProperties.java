package gstu.autosalon.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppProperties {
    private Properties properties;

    public AppProperties() {
        this.properties = new Properties();
    }

    public void load() throws IOException {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("app.properties")) {
            if (in == null) {
                throw new IOException("Файл конфигурации app.properties не найден!");
            }
            properties.load(in);
        }
    }

    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
}