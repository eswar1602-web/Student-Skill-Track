package util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Creates database connections. Settings come from environment variables
 * (SKILLTRACK_DB_URL, SKILLTRACK_DB_USER, SKILLTRACK_DB_PASSWORD) or, failing that,
 * from db.properties on the classpath (src/main/resources/db.properties, not committed;
 * copy db.properties.example to create it).
 */
public final class DBConnection {
    private static final Properties FILE = loadFile();
    private static final String URL = setting("SKILLTRACK_DB_URL", "db.url", "jdbc:mysql://localhost:3306/skilltrack");
    private static final String USERNAME = setting("SKILLTRACK_DB_USER", "db.user", "root");
    private static final String PASSWORD = setting("SKILLTRACK_DB_PASSWORD", "db.password", "");

    static {
        // Tomcat's webapp class loader is not scanned by DriverManager's ServiceLoader
        // at JVM start, so register the bundled MySQL driver explicitly.
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }

    private static String setting(String env, String key, String fallback) {
        String value = System.getenv(env);
        if (value == null || value.isBlank()) value = FILE.getProperty(key);
        return value == null || value.isBlank() ? fallback : value;
    }

    private static Properties loadFile() {
        Properties p = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) p.load(in);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
        return p;
    }
}
