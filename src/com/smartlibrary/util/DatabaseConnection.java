package com.smartlibrary.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Connection factory: each DAO operation owns and closes its connection. */
public class DatabaseConnection {
    private DatabaseConnection() { }

    public static Connection getConnection() throws SQLException {
        String url = System.getenv("SMART_LIBRARY_DB_URL");
        String user = System.getenv("SMART_LIBRARY_DB_USER");
        String password = System.getenv("SMART_LIBRARY_DB_PASSWORD");
        if (url == null || user == null || password == null
                || url.trim().isEmpty() || user.trim().isEmpty()) {
            throw new SQLException("Set SMART_LIBRARY_DB_URL, SMART_LIBRARY_DB_USER and "
                    + "SMART_LIBRARY_DB_PASSWORD, and add the Oracle JDBC driver to the classpath.");
        }
        if (!url.startsWith("jdbc:oracle:")) {
            throw new SQLException("SMART_LIBRARY_DB_URL must be an Oracle JDBC URL.");
        }
        Properties settings = new Properties();
        settings.setProperty("user", user);
        settings.setProperty("password", password);
        settings.setProperty("oracle.net.CONNECT_TIMEOUT", "10000");
        settings.setProperty("oracle.jdbc.ReadTimeout", "15000");
        return DriverManager.getConnection(url, settings);
    }
}
