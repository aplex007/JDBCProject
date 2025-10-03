/**
 * UtilityMenu provides diagnostic and administrative options
 * within the MusicStreamCLI application.
 *
 * This menu is primarily for troubleshooting and verifying
 * that the CLI is properly connected to the MySQL server.
 */

package ser322;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class UtilityMenu {
    private final Connection conn;
    private final Scanner in;

    public UtilityMenu(Connection conn, Scanner in) {
        this.conn = conn;
        this.in = in;
    }

    public void show() {
        while (true) {
            System.out.println("-- Utilities --");
            System.out.println("1) DBConnCheck (isValid + SELECT 1)");
            System.out.println("2) Show current schema");
            System.out.println("3) Use schema (set current catalog)");
            System.out.println("4) List tables in current schema");
            System.out.println("5) Server & driver info");
            System.out.println("0) Back");
            System.out.print("Choose: ");
            String c = in.nextLine().trim();
            System.out.println();

            switch (c) {
                case "1" -> dbConnCheck();
                case "2" -> showSchema();
                case "3" -> useSchema();
                case "4" -> listTables();
                case "5" -> info();
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void dbConnCheck() {
        try {
            boolean valid = conn.isValid(2);
            System.out.println("isValid: " + valid);
        } catch (SQLException e) {
            System.err.println("Error during connection validity check.");
            Utils.SqlErrorHandler(e);
            return;
        }

        final String sql = "SELECT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                System.out.println("Round-trip query OK (" + rs.getInt(1) + ")");
            }
        } catch (SQLException e) {
            System.err.println("Error executing DB connection check.");
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
        System.out.println();
    }

    private void showSchema() {
        try {
            String catalog = conn.getCatalog();
            System.out.println("Current schema: " + (catalog == null ? "(none)" : catalog));
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
        }
        System.out.println();
    }

    private void useSchema() {
        System.out.print("Schema name (e.g., Music Stream): ");
        String schema = in.nextLine().trim();
        try {
            conn.setCatalog(schema);
            System.out.println("Now using schema: " + schema);
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
        }
        System.out.println();
    }

    private void listTables() {
        final String sql = "SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA = ? ORDER BY TABLE_NAME";
        try {
            String schema = conn.getCatalog();
            if (schema == null || schema.isBlank()) {
                System.out.println("No current schema set. Choose 'Use schema' first.");
                return;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, schema);
                try (ResultSet rs = ps.executeQuery()) {
                    List<String> names = new ArrayList<>();
                    while (rs.next()) names.add(rs.getString(1));
                    if (names.isEmpty()) {
                        System.out.println("(no tables in schema '" + schema + "')");
                    } else {
                        System.out.println("Tables in '" + schema + "':");
                        for (String t : names) System.out.println(" - " + t);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
        System.out.println();
    }

    private void info() {
        try {
            DatabaseMetaData md = conn.getMetaData();
            System.out.println("Driver : " + md.getDriverName() + " " + md.getDriverVersion());
            System.out.println("DBMS   : " + md.getDatabaseProductName() + " " + md.getDatabaseProductVersion());
            System.out.println("User   : " + md.getUserName());
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
        }
        System.out.println();
    }
}
