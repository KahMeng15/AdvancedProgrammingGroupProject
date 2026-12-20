package com.smartlibrary.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Singleton connection manager for Oracle JDBC Database Connection.
 */
public class DatabaseConnection {

    // Default connection settings (fallback if db.properties is absent)
    private static String url = "jdbc:oracle:thin:@localhost:1521:xe";
    private static String username = "SYSTEM";
    private static String password = "password";
    private static final String DRIVER_CLASS = "oracle.jdbc.OracleDriver";

    // Load custom properties if db.properties exists on classpath
    static {
        loadProperties();
    }

    private DatabaseConnection() {}

    private static void loadProperties() {
        try (InputStream input = DatabaseConnection.class.getResourceAsStream("/db.properties")) {
            if (input != null) {
                Properties props = new Properties();
                props.load(input);
                url = props.getProperty("db.url", url);
                username = props.getProperty("db.username", username);
                password = props.getProperty("db.password", password);
            }
        } catch (Exception e) {
            System.err.println("[DatabaseConnection] Notice: db.properties not loaded, using default settings.");
        }
    }

    /**
     * Opens a fresh database connection. Callers own the returned connection
     * and close it (directly or via try-with-resources), so concurrent
     * readers never share or close each other's connection.
     *
     * @return new {@link Connection}
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER_CLASS);
            System.setProperty("oracle.jdbc.defaultRowPrefetch", "100");
            return DriverManager.getConnection(url, username, password);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Oracle JDBC Driver not found. Ensure ojdbc.jar is inside the lib/ folder.", e);
        }
    }

    /**
     * Kept for compatibility; no shared connection to close.
     */
    public static void closeConnection() {
    }

    /**
     * Checks whether the USERS table exists in the current Oracle schema.
     */
    public static boolean isDatabaseInitialized() {
        String query = "SELECT COUNT(*) FROM user_tables WHERE table_name = 'USERS'";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("[DatabaseConnection] Check tables error: " + e.getMessage());
        }
        return false;
    }

    /**
     * Initializes the database by executing statements from resources/schema.sql
     * if the schema has not already been created.
     */
    public static void initializeDatabase() {
        if (isDatabaseInitialized()) {
            System.out.println("[DatabaseConnection] Database tables already initialized.");
            return;
        }

        System.out.println("[DatabaseConnection] First run detected. Initializing database schema...");
        try (InputStream in = DatabaseConnection.class.getResourceAsStream("/schema.sql")) {
            if (in == null) {
                System.err.println("[DatabaseConnection] schema.sql not found in resources folder.");
                return;
            }

            for (String sql : parseStatements(new BufferedReader(new InputStreamReader(in)))) {
                try (Connection conn = getConnection();
                     Statement stmt = conn.createStatement()) {
                    stmt.execute(sql);
                } catch (SQLException ex) {
                    System.err.println("[DatabaseConnection] Warning executing: "
                            + firstLine(sql) + " -> " + ex.getMessage());
                }
            }
            System.out.println("[DatabaseConnection] Database schema initialized successfully.");
        } catch (Exception e) {
            System.err.println("[DatabaseConnection] Error initializing schema: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Splits a SQL script into executable statements. Lines before a ";" are
     * accumulated into one statement; a lone "/" terminates an anonymous
     * PL/SQL block (BEGIN ... END;).
     */
    private static List<String> parseStatements(BufferedReader reader) throws IOException {
        List<String> statements = new ArrayList<>();
        StringBuilder sqlBuilder = new StringBuilder();
        boolean inPlSqlBlock = false;
        String line;
        while ((line = reader.readLine()) != null) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                continue;
            }
            if (trimmed.equals("/")) {
                if (sqlBuilder.length() > 0) {
                    statements.add(sqlBuilder.toString().trim());
                    sqlBuilder.setLength(0);
                    inPlSqlBlock = false;
                }
                continue;
            }
            sqlBuilder.append(trimmed).append("\n");
            if (inPlSqlBlock) {
                continue;
            }
            if (trimmed.equalsIgnoreCase("BEGIN") || trimmed.equalsIgnoreCase("DECLARE")) {
                inPlSqlBlock = true;
                continue;
            }
            if (trimmed.endsWith(";")) {
                String sql = sqlBuilder.toString().trim();
                sqlBuilder.setLength(0);
                if (sql.endsWith(";")) {
                    sql = sql.substring(0, sql.length() - 1).trim();
                }
                if (!sql.isEmpty()) {
                    statements.add(sql);
                }
            }
        }
        if (sqlBuilder.length() > 0) {
            statements.add(sqlBuilder.toString().trim());
        }
        return statements;
    }

    private static String firstLine(String sql) {
        String line = sql.split("\n")[0];
        return line.length() > 80 ? line.substring(0, 80) : line;
    }

}
