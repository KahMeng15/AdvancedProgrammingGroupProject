package com.smartlibrary.util;

import java.io.InputStream;

/**
 * CI smoke test: verifies the compiled app is intact without needing a
 * display server or a live Oracle database. Run standalone:
 *
 *   java --module-path <javafx-lib> --add-modules javafx.controls \
 *        -cp "build/classes:deps/*" com.smartlibrary.util.SmokeTest
 *
 * Checks:
 *  1. JVM module system resolves JavaFX controls and ikonli modules.
 *  2. The Oracle JDBC driver class can be loaded from the classpath.
 *  3. Bundled resources (db.properties, css, images, SQL schema) resolve
 *     from the same classpath the app uses.
 */
public final class SmokeTest {

    private SmokeTest() {}

    public static void main(String[] args) throws Exception {
        int failures = 0;

        // 1. JavaFX module resolution
        try {
            Class.forName("javafx.application.Application");
            System.out.println("[OK] javafx.application.Application found");
        } catch (Throwable t) {
            failures++;
            System.err.println("[FAIL] JavaFX not on module path: " + t);
        }

        try {
            Class.forName("org.kordamp.ikonli.javafx.FontIcon");
            System.out.println("[OK] ikonli-javafx found");
        } catch (Throwable t) {
            failures++;
            System.err.println("[FAIL] ikonli not on module path: " + t);
        }

        // 2. Oracle JDBC driver (same class DatabaseConnection loads)
        try {
            Class.forName("oracle.jdbc.OracleDriver");
            System.out.println("[OK] Oracle JDBC driver found");
        } catch (Throwable t) {
            failures++;
            System.err.println("[FAIL] Oracle driver not on classpath: " + t);
        }

        // 3. Bundled resources resolve from classpath root
        String[] resources = { "/db.properties.example", "/css/style.css", "/schema.sql" };
        for (String res : resources) {
            try (InputStream in = SmokeTest.class.getResourceAsStream(res)) {
                if (in == null) throw new IllegalStateException("not found on classpath");
                System.out.println("[OK] resource " + res);
            } catch (Throwable t) {
                failures++;
                System.err.println("[FAIL] resource " + res + ": " + t);
            }
        }

        if (failures > 0) {
            System.err.println("SMOKE TEST FAILED: " + failures + " failure(s)");
            System.exit(1);
        }
        System.out.println("SMOKE TEST PASSED");
    }
}
