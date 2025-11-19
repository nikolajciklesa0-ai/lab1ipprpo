package gstu.autosalon.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.InputStream;
import java.util.Properties;
import javax.swing.JOptionPane;

public class ConnectionManager {
    private static String URL;
    private static String USER;
    private static String PASSWORD;

    private static boolean initialized = false;

    private static void loadProperties() {
        if (initialized) return;

        Properties props = new Properties();
        try (InputStream input = ConnectionManager.class.getClassLoader()
                .getResourceAsStream("app.properties")) {

            if (input == null) {
                throw new RuntimeException("Не найден файл app.properties");
            }

            props.load(input);

            URL = props.getProperty("db_url");
            USER = props.getProperty("db_user");
            PASSWORD = props.getProperty("db_pass");

            if (URL == null || USER == null || PASSWORD == null) {
                throw new RuntimeException("В файле app.properties отсутствуют необходимые свойства: db_url, db_user, db_pass");
            }

            initialized = true;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Ошибка загрузки настроек БД: " + e.getMessage() +
                            "\nУбедитесь, что файл app.properties существует и содержит правильные настройки",
                    "Ошибка конфигурации",
                    JOptionPane.ERROR_MESSAGE);
            throw new RuntimeException("Ошибка инициализации ConnectionManager", e);
        }
    }

    public static Connection getConnection() {
        if (!initialized) {
            loadProperties();
        }

        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Ошибка подключения к БД: " + e.getMessage() +
                            "\nУбедитесь, что:\n" +
                            "1. MySQL сервер запущен\n" +
                            "2. База данных существует\n" +
                            "3. Параметры подключения в app.properties правильные",
                    "Ошибка БД",
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    public static boolean testConnection() {
        if (!initialized) {
            loadProperties();
        }

        try (Connection conn = getConnection()) {
            return conn != null;
        } catch (Exception e) {
            return false;
        }
    }
}