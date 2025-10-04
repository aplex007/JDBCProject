/**
 * Utility methods shared across menus in the MusicStreamCLI application.
 *
 * Provides helper functions for:
 * - Handling user input (cancel, required fields, dates, integers, etc.)
 * - Printing confirmation prompts and reviews
 * - Displaying SQL error messages
 */

package ser322;

import java.sql.SQLException;
import java.util.Scanner;

public class Utils {

    public static boolean isCancel(String s) {
        if (s == null) return true;
        s = s.trim();
        return s.isEmpty() || s.equalsIgnoreCase("q") || s.equalsIgnoreCase("quit")
                || s.equalsIgnoreCase("cancel") || s.equals("0") || s.equalsIgnoreCase("back");
    }

    public static String readLineOrCancel(Scanner in, String prompt) {
        System.out.print(prompt);
        String s = in.nextLine();
        if (isCancel(s)) {
            System.out.println("(Operation cancelled)\n");
            return null;
        }
        return s.trim();
    }

    public static String readNonEmptyOrCancel(Scanner in, String prompt) {
        while (true) {
            String s = readLineOrCancel(in, prompt + " (or 'q' to cancel): ");
            if (s == null) return null;
            if (!s.isBlank()) return s.trim();
            System.out.println("Value is required. Try again.");
        }
    }

    public static java.sql.Date readDateOrCancel(Scanner in, String prompt) {
        while (true) {
            String s = readLineOrCancel(in, prompt + " YYYY-MM-DD (or 'q' to cancel): ");
            if (s == null) return null;
            try {
                return java.sql.Date.valueOf(s.trim());
            } catch (IllegalArgumentException iae) {
                System.out.println("Invalid date. Use YYYY-MM-DD.");
            }
        }
    }

    public static Integer readIntOrCancel(Scanner in, String prompt) {
        while (true) {
            String s = readLineOrCancel(in, prompt + " (or 'q' to cancel): ");
            if (s == null) return null;
            try {
                return Integer.valueOf(s.trim());
            } catch (NumberFormatException nfe) {
                System.out.println("Invalid integer. Try again.");
            }
        }
    }

    public static boolean confirmProceed(Scanner in, String message) {
        System.out.print(message + " [y/N]: ");
        String s = in.nextLine().trim();
        boolean ok = s.equalsIgnoreCase("y") || s.equalsIgnoreCase("yes");
        if (!ok) System.out.println("(Operation cancelled)\n");
        return ok;
    }

    public static void printReview(String[][] kv) {
        System.out.println("Review your entry:");
        for (String[] pair : kv) {
            String k = pair[0], v = pair[1];
            System.out.println(" - " + k + ": " + (v == null ? "" : v));
        }
        System.out.println();
    }

    public static void SqlErrorHandler(SQLException e) {
        System.err.println("SQL error: " + e.getMessage());
        int code = e.getErrorCode();
        String hint = null;
        switch (code) {
            case 1045: hint = "Auth failed (check username/password & host grants)."; break;
            case 1049: hint = "Unknown database in JDBC URL."; break;
            case 1146: hint = "Table not found (check schema/table names)."; break;
            case 1054: hint = "Column not found (check column names/aliases)."; break;
            case 1062: hint = "Duplicate key (PRIMARY/UNIQUE violation)."; break;
            case 1216: hint = "Foreign key violation."; break;
            case 1217: hint = "Foreign key constraint violation."; break;
            case 2002: hint = "Connect error (check MySQL running and port)."; break;
            case 2003: hint = "Cannot connect to MySQL (server/host/port)."; break;
        }
        if (hint != null) System.err.println("Hint: " + hint);
    }

    public static boolean isQuitWord(String s) {
        if (s == null) return true;
        s = s.trim();
        return s.equalsIgnoreCase("q") || s.equalsIgnoreCase("quit")
                || s.equalsIgnoreCase("cancel") || s.equalsIgnoreCase("back")
                || s.equals("0");
    }


}
