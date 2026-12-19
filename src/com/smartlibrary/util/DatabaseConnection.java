package com.smartlibrary.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Singleton connection manager for Oracle JDBC Database Connection.
 * 
 * Configurations:
 * - Oracle JDBC URL (e.g. jdbc:oracle:thin:@localhost:1521:xe or university server)
 * - Username & Password
 * - Configurable via db.properties or default fallback values
 * 
 * Assigned to: KM (Database Lead)
 */
public class DatabaseConnection {

    // Default connection settings (fallback if db.properties is absent)
    private static String url = "jdbc:oracle:thin:@localhost:1521:xe";
    private static String username = "SYSTEM";
    private static String password = "password";
    private static final String DRIVER_CLASS = "oracle.jdbc.OracleDriver";

    private static Connection connection = null;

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
     * Retrieves the singleton active database connection.
     * Re-opens the connection if it was closed or not yet initialized.
     *
     * @return active {@link Connection}
     * @throws SQLException if connection fails
     */
    public static synchronized Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName(DRIVER_CLASS);
                // Oracle fetches only 10 rows per network round trip by
                // default; a larger batch means fewer round trips per query
                System.setProperty("oracle.jdbc.defaultRowPrefetch", "100");
                connection = DriverManager.getConnection(url, username, password);
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("Oracle JDBC Driver not found. Ensure ojdbc.jar is inside the lib/ folder.", e);
        }
        return connection;
    }

    /**
     * Gracefully closes the active database connection.
     */
    public static synchronized void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    System.out.println("[DatabaseConnection] Connection closed.");
                }
            } catch (SQLException e) {
                System.err.println("[DatabaseConnection] Error closing connection: " + e.getMessage());
            } finally {
                connection = null;
            }
        }
    }

    /**
     * Checks if the database is reachable.
     *
     * @return true if connection succeeds, false otherwise
     */
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("[DatabaseConnection] Connection test failed: " + e.getMessage());
            return false;
        }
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

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in));
                 Connection conn = getConnection();
                 Statement stmt = conn.createStatement()) {

                StringBuilder sqlBuilder = new StringBuilder();
                String line;
                boolean inPlSqlBlock = false;

                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("--")) {
                        continue;
                    }
                    if (line.equalsIgnoreCase("BEGIN")) {
                        inPlSqlBlock = true;
                        continue;
                    }
                    if (inPlSqlBlock) {
                        if (line.equals("/") || line.equalsIgnoreCase("END;")) {
                            inPlSqlBlock = false;
                        }
                        continue;
                    }

                    sqlBuilder.append(line).append(" ");
                    if (line.endsWith(";")) {
                        String sql = sqlBuilder.toString();
                        sql = sql.substring(0, sql.length() - 1).trim(); // remove trailing semicolon
                        sqlBuilder.setLength(0);

                        try {
                            stmt.execute(sql);
                        } catch (SQLException ex) {
                            // Suppress drop table errors if table does not exist
                            if (!sql.toUpperCase().startsWith("DROP")) {
                                System.err.println("[DatabaseConnection] Warning executing: " + sql + " -> " + ex.getMessage());
                            }
                        }
                    }
                }
                System.out.println("[DatabaseConnection] Database schema initialized successfully.");
            }
        } catch (Exception e) {
            System.err.println("[DatabaseConnection] Error initializing schema: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Standalone main method to test connectivity and schema initialization.
     */
    public static void main(String[] args) {
        System.out.println("=== Testing Database Connection ===");
        boolean connected = testConnection();
        if (connected) {
            System.out.println(">> Database Connection SUCCESSFUL!");
            System.out.println("\n=== Initializing Database Schema ===");
            initializeDatabase();
            System.out.println(">> Tables initialized? " + isDatabaseInitialized());

            // Verify sample data
            try (Connection conn = getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT user_id, name, user_type FROM USERS")) {
                System.out.println("\n--- Existing Users in Database ---");
                while (rs.next()) {
                    System.out.printf("  - [%s] %s (%s)%n",
                            rs.getString("user_id"),
                            rs.getString("name"),
                            rs.getString("user_type"));
                }
            } catch (SQLException e) {
                System.err.println("Query test error: " + e.getMessage());
            }

            closeConnection();
        } else {
            System.err.println(">> Database Connection FAILED! Check db.properties settings.");
        }
    }
}


