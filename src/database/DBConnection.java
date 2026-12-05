package database;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    private static final String DEFAULT_URL =
        "jdbc:mysql://localhost:3306/home_delivery_db"
        + "?useSSL=false&allowPublicKeyRetrieval=true";

    private static final Properties CONFIG = loadConfig();
    private DBConnection() { }

    private static Properties loadConfig() {
        Properties props = new Properties();

        String[] candidates = { "src/config.properties", "config.properties", "../config.properties" };
        for (String path : candidates) {
            try (InputStream in = new FileInputStream(path)) {
                props.load(in);
                break;
            } catch (IOException ignored) {
                // try the next location
            }
        }
        return props;
    }

    public static String setting(String key, String envName, String defaultValue) {
        String env = envName == null ? null : System.getenv(envName);
        if (env != null && !env.isEmpty()) 
            return env;
        return CONFIG.getProperty(key, defaultValue);
    }

    public static Connection getConnection() throws SQLException {
        String url = setting("db.url", "DB_URL", DEFAULT_URL);
        String user = setting("db.user", "DB_USER", "root");
        String password = setting("db.password", "DB_PASSWORD", "");

        DriverManager.setLoginTimeout(5);   // do not freeze the window for long
        return DriverManager.getConnection(url, user, password);
    }

    /* Quick check used when the program starts. */
    public static void testConnection() throws SQLException {
        try (Connection ignored = getConnection()) {
            // connection opened and closed successfully
        }
    }
}
