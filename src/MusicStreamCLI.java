/**
 * SER322 - Group 4 - Deliverable 4 - CLI UI menu and submenu setup
 * @authors Julie De La Rosa, Shazeb Mallick, Ben Kelleher, Joseph Jernigan
 * @version 1.1 Oct. 1, 2025
 *
 *
 */

package ser322;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * MusicStreamCLI is a simple CLI UI that utilizes SQL to access the Music Stream Database.
 * Once connected using CMD, users can view, insert, update, and delete entries as well as run general preloaded queries.
 * This program assumes the schema and initial sample data already exists.
 * ------------------------------------------------------------
 *
 * Error handling:
 * - Args echo with masked password
 * - Clear usage block and user-friendly message prints
 * - SQL error handler with hints + SQLState
 *
 * Build (Windows CMD):
 * :: Set the JDBC driver JAR for this session (choose one)
 * * If the JAR is in your project's lib folder
 * set "JAR=%CD%\lib\mysql-connector-j-9.2.0.jar"
 * Or an absolute path:
 * set "JAR=C:\full\path\to\mysql-connector-j-9.2.0.jar"
 *
 * if not exist out mkdir out
 * javac -cp ".;%JAR%" -d out "src\ser322\MusicStreamCLI.java"
 *
 * Run (Windows CMD) — Option A: WITHOUT default schema (set it in-app via Utilities → Use schema)
 * java -cp "out;%JAR%" ^
 * ser322.MusicStreamCLI ^
 * jdbc:mysql://localhost:3306/ ^
 * <DB_USER> ^
 * "<DB_PASSWORD>" ^
 * com.mysql.cj.jdbc.Driver
 *
 * Run (Windows CMD) — Option B: WITH default schema (space URL-encoded)
 * java -cp "out;%JAR%" ^
 * ser322.MusicStreamCLI ^
 * jdbc:mysql://localhost:3306/Music%20Stream ^
 * <DB_USER> ^
 * "<DB_PASSWORD>" ^
 * com.mysql.cj.jdbc.Driver
 *
 * Build + Run (one-liner, with default schema):
 * set "JAR=%CD%\lib\mysql-connector-j-9.2.0.jar" & ^
 * if not exist out mkdir out & ^
 * javac -cp ".;%JAR%" -d out "src\ser322\MusicStreamCLI.java" & ^
 * java -cp "out;%JAR%" ser322.MusicStreamCLI jdbc:mysql://localhost:3306/Music%20Stream <DB_USER> "<DB_PASSWORD>" com.mysql.cj.jdbc.Driver
 *
 * Examples:
 * :: Without schema (set in Utilities → Use schema → "Music Stream")
 * java -cp "out;lib\mysql-connector-j-9.2.0.jar" ser322.MusicStreamCLI jdbc:mysql://localhost:3306/ root "p@ss*word" com.mysql.cj.jdbc.Driver
 *
 * :: With schema in URL (note the %20 for space)
 * java -cp "out;lib\mysql-connector-j-9.2.0.jar" ser322.MusicStreamCLI jdbc:mysql://localhost:3306/Music%20Stream root "p@ss*word" com.mysql.cj.jdbc.Driver
 *
 * Notes:
 *  - The schema name contains a space ("Music Stream"). Either:
 *      a) URL-encode the space (Music%20Stream) in the JDBC URL, or
 *      b) Use fully-qualified, backticked names: `Music Stream`.`Artist`.
 *  - This CLI keeps the connection open and returns to the main menu
 *    after each action until user chooses to Exit.
 */

public class MusicStreamCLI {
    private final Connection conn; //Hold open connection for this CLI instance.
    private final Scanner in; //Read input scanner for CLI menu choices.

    public MusicStreamCLI(Connection conn) { //Constructor for connection.
        this.conn = conn; //Store connection.
        this.in = new Scanner(System.in); //Scanner for system.in
    }
    /**
     * Program entry point. Parses Args, Loads Driver, Connects to DataBase, Executes command and handles a commit or rollback for Dml1.
     *
     * @param args [0]=url, [1]=user, [2]=password, [3]=driver class, [4]=command, [5+]=command params
     *
     * Command Line Instructions
     *  Run as:java -cp ".;mysql-connector-j-9.0.0.jar" ser322.JdbcLab <url> <user> <password> <driver> <command>
     */

    public static void main(String[] args) {
        int n = args.length; //Arg length.

        for (int i = 0; i < args.length; i++) { //Print loop to display entered args.
            String shown = (i == 2) ? "****" : args[i]; //Mask password on print.
            System.out.println(String.format("args[%d]: %s", i, shown));
        }
        System.out.println(); //Spacing line.

        if (n < 4) { //Check to make sure correct # of args are listed. Required (url, user, password, drive). Error prints for issues.
            System.err.println("Not enough arguments: expected 4, but received " + n + ".");
            System.err.println("Provide: <url> <user> <password> <driver>");
            System.err.println(); //Spacing line.
            System.err.println("Example:"); //Give example to user.
            System.err.println(" java -cp \"out;<jar>\" ser322.MusicStreamCLI jdbc:mysql://localhost:3306/Music%20Stream root \"p@ss*word\" com.mysql.cj.jdbc.Driver");
            System.err.println("Try: wrap passwords containing special characters (e.g., *) in quotes.");
            System.exit(2); //Exit with error code.
        }

        final String url = args[0]; //Final entries after check.
        final String user = args[1];
        final String password = args[2];
        final String driver = args[3];

        try {
            Class.forName(driver); //Driver Load for DriverManager.
        } catch (ClassNotFoundException e) {
            System.err.println("Driver not found: " + driver); //Error feedback print if driver isn't found.
            System.exit(3); //Exit with error code.
            return;
        }

        Connection conn = null; //Set conn initially to null for finally close section below.
        try {
            conn = DriverManager.getConnection(url, user, password); // Driver connection.
            System.out.println("Connected to database:" + url + " successfully"); // Connection success message
            System.out.println(); //Spacing line.

            conn.setAutoCommit(true); //Autocommit On

            try {
                conn.setCatalog("Music Stream"); //Set the default schema for the program to Music Stream to work without qualifiers.
            } catch (SQLException e) {
                System.err.println("Could not set default schema to 'Music Stream'. You can set it via Utilities → Use schema.");
                SqlErrorHandler(e);
            }

            new MusicStreamCLI(conn).loop(); //Run the UI loop while connection remains open.

            System.out.println("Connection closing..."); //Informative message at program end.
        } catch (SQLException e) { //Error print for connection/configuration issue.
            System.err.println("Failed to connect with the provided URL/user/password."); // Summary line
            SqlErrorHandler(e); //Detailed SQLState/vendor code + hint.
            System.exit(5); //Exit with error code for SQL issue.
        } finally { //Ensure the connection is closed, and notify the user.
            if (conn != null) { //Only attempt to close if it was actually opened
                try { conn.close(); //Close connection.
                    System.out.println("Connection closed."); } // Closure confirmation
                catch (SQLException ce) { //Closing failed
                    System.err.println("Failed to close connection: " + ce.getMessage()); // Print close error
                }
            }
        }
    }



//Entry into each menu. (Within each submenu implement Insert, Update, Delete, and LIst SQL methods)

    private void loop() { //CLI UI Loop to keep menu running until exit.
        while (true) { //While loop until user exits.
            System.out.println("==== Music Stream App ===="); //Menu header
            System.out.println("1) Artists"); //Artist menu (StageName, DebutDate, RealName)
            System.out.println("2) Albums"); //Album menu (Title, ReleaseDate)
            System.out.println("3) Songs"); //Song menu (Title, ReleaseDate, Songwriter, Duration)
            System.out.println("4) Producers"); //Producer menu (Name)
            System.out.println("5) Genres"); //Genre menu (Name)
            System.out.println("6) Relationships"); //ProducedBy / RecordedBy / PerformedBy / Has / BelongsTo
            System.out.println("7) Prebuilt queries"); //Add queries for searches: songs by artist, tracks on album, songs in genre, counts, albums by producer
            System.out.println("8) Utilities"); //Database connection check, Show/Use schema, List tables, Server info
            System.out.println("0) Exit"); //Exit the program
            System.out.print("Choose: "); //User Prompt
            String c = in.nextLine().trim(); //Read in input and trim.
            System.out.println(); //Spacing line.
            switch (c) { //Switch to based on user selection
                case "1" -> artistsMenu(); //Go to Artists submenu
                case "2" -> albumsMenu(); //Go to Albums submenu
                case "3" -> songsMenu(); //Go to Songs submenu
                case "4" -> producersMenu(); //Go to Producers submenu
                case "5" -> genresMenu(); //Go to Genres submenu
                case "6" -> relationshipsMenu(); //Go to Relationships submenu
                case "7" -> queriesMenu(); //Go to Prebuilt queries submenu
                case "8" -> utilitiesMenu(); //Go to Utilities submenu
                case "0" -> { System.out.println("Goodbye!"); //Exit message
                    return; } //Exit loop/program
                default -> System.out.println("Invalid choice. "); //Unknown input
            }
        }
    }

//Submenus (Will need to create SQL methods for each selection within the menu (Insert, Update, Delete, List)

    private void artistsMenu() { //Artist submenu with classic SQL methods implemented
        while (true) {
            System.out.println("-- Artists --");
            System.out.println("1) Add artist");    // INSERT
            System.out.println("2) Edit artist");   // UPDATE
            System.out.println("3) List artists");  // SELECT list
            System.out.println("4) Search artists");// SELECT with filters
            System.out.println("5) Delete artist"); // DELETE
            System.out.println("0) Back");
            System.out.print("Choose: ");
            String c = in.nextLine().trim(); //Read in input and trim.
            System.out.println(); //Spacing line.
            switch (c) { //Switch to based on user selection
                case "1" -> addArtist();
                case "2" -> editArtist();
                case "3" -> listArtists();
                case "4" -> searchArtists();
                case "5" -> deleteArtist();
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    //Artists SQL methods

    private void addArtist() { //INSERT Artist row. User prompts for each section and option to quit during entry.
        String stage = readNonEmptyOrCancel("Artist StageName"); //Required StageName or cancel
        if (stage == null) return;

        java.sql.Date debut = readDateOrCancel("Artist DebutDate"); //Required DebutDate cancel
        if (debut == null) return;

        System.out.print("Artist RealName (optional; Enter = NULL; or 'q' to cancel): "); //Prompt optional RealName. (Ok if null)
        String rn = in.nextLine(); //Read raw input
        if (isCancel(rn)) { System.out.println("(Operation cancelled)\n"); return; }
        String realName = rn.trim().isEmpty() ? null : rn.trim();//Empty -> NULL, or trimmed value

        printReview(new String[][]{ //Display summary for user before committing.
                {"StageName", stage},
                {"DebutDate", debut.toString()},
                {"RealName", (realName == null ? "" : realName)}
        });
        if (!confirmProceed("Insert this artist?")) return; //Require user confirmation.

        final String sql = "INSERT INTO Artist (StageName, DebutDate, RealName) VALUES (?, ?, ?)"; //SQL Insert statement
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepared statement.
            ps.setString(1, stage); //Bind StageName.
            ps.setDate(2, debut); //Bind DebutDate.
            if (realName == null) ps.setNull(3, Types.VARCHAR); else ps.setString(3, realName); //Bind RealName or NULL.
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Artist inserted.\n" : "No rows inserted.\n"); //User feedback print.
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            SqlErrorHandler(e); //User Friendly SQL error hints.
        }
    }

    private void editArtist() { //UPDATE Artist row by PK. User prompts for each section and option to quit during entry.
        String oldStage; //Identify existing row: StageName.
        while (true) { //loop so user can type 'list' and come back
            String s = readLineOrCancel("Enter StageName to edit (type 'list' to list all; or 'q' to cancel): "); //updated prompt + list affordance
            if (s == null) return; //User quit.
            if (s.equalsIgnoreCase("list")) { listArtists(); continue; } //Show current rows, then re-prompt
            if (!s.isBlank()) { oldStage = s; break; } //got a value
            System.out.println("Value is required. Try again."); //empty -> reprompt
        }

        java.sql.Date oldDebut;  //Identify existing row: DebutDate
        while (true) { //same pattern for debut date (optional but handy)
            String s = readLineOrCancel("Enter DebutDate YYYY-MM-DD (type 'list' to list all; or 'q' to cancel): "); //updated prompt + list affordance
            if (s == null) return; //User quit.
            if (s.equalsIgnoreCase("list")) { listArtists(); continue; } //Show table, then re-prompt
            try { oldDebut = java.sql.Date.valueOf(s.trim()); break; } //strict parse
            catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); }
        }

        final String sel = "SELECT StageName, DebutDate, RealName FROM Artist WHERE StageName=? AND DebutDate=?"; //SQL Select statement
        String currStage = null, currReal = null; //Placeholders for current values
        java.sql.Date currDebut = null; //Current debut
        try (PreparedStatement ps = conn.prepareStatement(sel)) { //Prepared statement select
            ps.setString(1, oldStage); //Bind StageName
            ps.setDate(2, oldDebut); //Bind DebutDate
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) { //If no match found
                    System.out.println("No matching artist found.\n");  //User notification print.
                    return;
                }
                currStage = rs.getString("StageName");  //Read current StageName
                currDebut = rs.getDate("DebutDate"); //Read current DebutDate
                currReal  = rs.getString("RealName"); //Read current RealName (nullable)
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sel); //Show attempted SQL
            SqlErrorHandler(e); //User Friendly hints.
            return;
        }

        System.out.print("New StageName (Enter to keep '" + currStage + "', or 'q' to cancel): "); //User prompt for new StageName
        String s1 = in.nextLine(); //Read user input
        if (isCancel(s1)) { System.out.println("(Operation cancelled)\n"); return; } //User can cancel.
        String newStage = s1.trim().isEmpty() ? currStage : s1.trim();

        System.out.print("New DebutDate YYYY-MM-DD (Enter to keep " + currDebut + ", or 'q' to cancel): "); //User prompt for new date
        String s2 = in.nextLine(); //Read user input.
        if (isCancel(s2)) { System.out.println("(Operation cancelled)\n"); return; } //User can cancel.
        java.sql.Date newDebut;
        if (s2.trim().isEmpty()) newDebut = currDebut;
        else {
            try { newDebut = java.sql.Date.valueOf(s2.trim()); } //Parsing for strict date
            catch (IllegalArgumentException iae) {
                System.out.println("Invalid date. Use YYYY-MM-DD.\n"); //User feedback for invalid format.
                return;
            }
        }

        System.out.print("New RealName (Enter to keep " +
                (currReal == null ? "(NULL)" : "'" + currReal + "'")
                + "; '-' or 'NULL' to set NULL; or 'q' to cancel): "); //User prompt for new real name
        String s3 = in.nextLine();  //Read user input
        if (isCancel(s3)) { System.out.println("(Operation cancelled)\n"); return; } //User can cancel
        String newReal;
        boolean setNull = s3.equalsIgnoreCase("-") || s3.equalsIgnoreCase("NULL"); // explicit null directive
        if (s3.trim().isEmpty()) newReal = currReal; //Keep current (which may be null)
        else if (setNull) newReal = null; //Set to NULL
        else newReal = s3.trim(); //Or set new value

        printReview(new String[][]{ //Display summary for user before committing.
                {"Old StageName", oldStage},
                {"Old DebutDate", oldDebut.toString()},
                {"New StageName", newStage},
                {"New DebutDate", newDebut.toString()},
                {"New RealName", (newReal == null ? "" : newReal)}
        });
        if (!confirmProceed("Apply this update?")) return; //Require user confirmation.

        final String upd = "UPDATE Artist SET StageName=?, DebutDate=?, RealName=? WHERE StageName=? AND DebutDate=?"; //Update by PK SQL statement.
        try (PreparedStatement ps = conn.prepareStatement(upd)) { //Prepared statement for update
            ps.setString(1, newStage); //Bind new StageName
            ps.setDate(2, newDebut); //Bind new DebutDate
            if (newReal == null) ps.setNull(3, Types.VARCHAR); else ps.setString(3, newReal); //Bind RealName/NULL
            ps.setString(4, oldStage); //Bind old StageName (PK)
            ps.setDate(5, oldDebut);  //Bind old DebutDate (PK)
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Artist updated.\n" : "No matching row updated.\n"); //User notification print.
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + upd); //Show attempted SQL
            SqlErrorHandler(e); //User Friendly hints.
        }
    }


    private void listArtists() { //SELECT all artists to list and print for user.
        final String sql = "SELECT StageName, DebutDate, RealName FROM Artist ORDER BY StageName, DebutDate"; //SQL statement for list.
        final int w1 = 24, w2 = 12, w3 = 24; //Column widths for printing.
        System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s%n", //Header row.
                "StageName", "DebutDate", "RealName");
        System.out.println("-".repeat(w1 + w2 + w3 + 4)); //Add rule line.
        try (PreparedStatement ps = conn.prepareStatement(sql); //Prepared statement for query
             ResultSet rs = ps.executeQuery()) {
            boolean any = false;  //Set Any to false for emptiness.
            while (rs.next()) {  //While loop to iterate rows.
                any = true; //If found at least one set Any to True.
                String stage = rs.getString("StageName"); //Read values
                Date debut   = rs.getDate("DebutDate");
                String real  = rs.getString("RealName");
                System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s%n", //Print out row.
                        (stage == null ? "" : stage),
                        (debut == null ? "" : debut.toString()),
                        (real == null ? ""  : real));
            }
            if (!any) System.out.println("(no rows)"); //User feedback print for empty rows.
            System.out.println(); //Spacing line.
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);  //Show attempted SQL
            SqlErrorHandler(e);  //User Friendly hints.
        }
    }

    private void searchArtists() { //Artists search for using StageName, RealName, or Date. (partial text contains for names).
        String term = readLineOrCancel(
                "StageName/RealName contains OR DebutDate YYYY-MM-DD (type 'list' to list all; 'q' to cancel): ");                                                                     // single prompt for all modes
        if (term == null) return; //User can cancel.
        term = term.trim(); //Trim to normalize input.

        if (term.equalsIgnoreCase("list")) { //User option to list all, instead of search.
            listArtists(); //Call to listArtists method. (re-use)
            return;
        }
        if (term.isEmpty()) { //User prompt if nothing entered.
            System.out.println("(Nothing entered. Type 'list' to show all.)\n");
            return;
        }

        boolean byDate = false; //Set byDate flag to false. (search mode used)
        java.sql.Date d = null; //Create placeholder for parsed date.
        try { d = java.sql.Date.valueOf(term); byDate = true; } //Try for parse date as YYYY-MM-DD
        catch (IllegalArgumentException ignore) {} //Not a date -> text mode

        final String sql = byDate //Pick SQL by mode
                ? "SELECT StageName, DebutDate, RealName FROM Artist WHERE DebutDate = ? ORDER BY StageName, DebutDate"  //SQL Select statements for entries.
                : "SELECT StageName, DebutDate, RealName FROM Artist WHERE StageName LIKE ? OR RealName LIKE ? ORDER BY StageName, DebutDate";

        final int w1 = 24, w2 = 12, w3 = 24; //Widths for formatted printing.
        System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s%n", "StageName", "DebutDate", "RealName"); //Header row.

        System.out.println("-".repeat(w1 + w2 + w3 + 4)); //Add rule line

        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepared statement for date.
            if (byDate) {
                ps.setDate(1, d); //Bind date for match.
            } else {
                String like = "%" + term + "%"; //LIKE pattern
                ps.setString(1, like); //StageName LIKE ?
                ps.setString(2, like); //RealName LIKE ?
            }
            try (ResultSet rs = ps.executeQuery()) { //Execute query.
                boolean any = false; //Set Any to false for emptiness.
                while (rs.next()) {
                    any = true;  //While loop to iterate rows.
                    String stage = rs.getString("StageName"); //Read values.
                    Date debut   = rs.getDate("DebutDate");
                    String real  = rs.getString("RealName");
                    System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s%n", //Print out row.
                            (stage == null ? "" : stage),
                            (debut == null ? "" : debut.toString()),
                            (real == null ? ""  : real));
                }
                if (!any) System.out.println("(no rows)"); //User feedback print for empty rows.
                System.out.println();   //Spacing line.
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            SqlErrorHandler(e);  //User Friendly hints.
        }
    }

    private void deleteArtist() { //DELETE Artist by composite PK. Clear prompts + list affordance.
        String stage; //PK part 1
        while (true) { //Loop so user can type 'list' and come back
            String s = readLineOrCancel("Enter StageName to delete (type 'list' to list artists; or 'q' to cancel): "); //Explicit delete prompt
            if (s == null) return; //User quit.
            if (s.equalsIgnoreCase("list")) { listArtists(); continue; } //Show current rows, then re-prompt
            if (!s.isBlank()) { stage = s; break; } //Got a value
            System.out.println("Value is required. Try again."); //Empty -> reprompt
        }

        java.sql.Date debut; //PK part 2
        while (true) { //Same pattern for date
            String s = readLineOrCancel("Enter DebutDate YYYY-MM-DD (type 'list' to list artists; or 'q' to cancel): "); //Explicit delete prompt
            if (s == null) return; //User quit.
            if (s.equalsIgnoreCase("list")) { listArtists(); continue; } //Show table, then re-prompt
            try { debut = java.sql.Date.valueOf(s.trim()); break; } //Strict parse
            catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); } //Bad date -> reprompt
        }

        System.out.println("WARNING: Deleting may cascade to related rows (RecordedBy/PerformedBy)."); //Cascade reminder
        printReview(new String[][]{ //Display summary for user before committing.
                {"StageName", stage},
                {"DebutDate", debut.toString()}
        });
        if (!confirmProceed("Delete this artist?")) return; //Require user confirmation.

        final String sql = "DELETE FROM Artist WHERE StageName=? AND DebutDate=?"; //SQL statement using composite PK
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepared statement for delete
            ps.setString(1, stage); //Bind StageName
            ps.setDate(2, debut); //Bind DebutDate
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Artist deleted.\n" : "No matching artist (0 rows deleted).\n"); //User feedback print
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            SqlErrorHandler(e); //User-friendly hints
        }
    }


    private void albumsMenu() { //Album submenu with classic SQL methods implemented
        while (true) {
            System.out.println("-- Albums --");
            System.out.println("1) Add album");
            System.out.println("2) Edit album");
            System.out.println("3) List albums");
            System.out.println("4) Search albums");
            System.out.println("5) Delete album");
            System.out.println("0) Back");
            System.out.print("Choose: ");
            String c = in.nextLine().trim();
            System.out.println();
            switch (c) {
                case "1" -> addAlbum();
                case "2" -> editAlbum();
                case "3" -> listAlbums();
                case "4" -> searchAlbums();
                case "5" -> deleteAlbum();
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
    private void addAlbum() { //INSERT Album row. User prompts for each section and option to quit during entry.
        String title = readNonEmptyOrCancel("Album Title"); //Required Title or cancel
        if (title == null) return;

        java.sql.Date releaseDate = readDateOrCancel("Album ReleaseDate"); //Required ReleaseDate
        if (releaseDate == null) return;

        printReview(new String[][]{ //Display summary for user before committing
                {"Title", title},
                {"ReleaseDate", releaseDate.toString()}
        });
        if (!confirmProceed("Insert this album?")) return; //Require user confirmation

        final String sql = "INSERT INTO Album (Title, ReleaseDate) VALUES (?, ?)"; //SQL Insert statement
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepared statement
            ps.setString(1, title); //Bind Title
            ps.setDate(2, releaseDate); //Bind ReleaseDate
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Album inserted.\n" : "No rows inserted.\n"); //User feedback
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            SqlErrorHandler(e); //User Friendly hints
        }

    }

    private void editAlbum() { //UPDATE Album by PK (Title + ReleaseDate)
        // Prompt user for existing Album PK

        String oldTitle; //Required
        while (true) { // loop so user can type 'list' and come back
            String s = readLineOrCancel("Enter Album Title to edit (type 'list' to list all; or 'q' to cancel): "); // updated prompt + list affordance
            if (s == null) return; // User cancelled
            if (s.equalsIgnoreCase("list")) { listAlbums(); continue; } // Show current rows, then re-prompt
            if (!s.isBlank()) { oldTitle = s.trim(); break; } // got a value
            System.out.println("Value is required. Try again."); // empty -> reprompt
        }

        java.sql.Date oldRelease; // Required
        while (true) { // same pattern for release date
            String s = readLineOrCancel("Enter ReleaseDate YYYY-MM-DD (type 'list' to list all; or 'q' to cancel): "); // updated prompt + list affordance
            if (s == null) return; // User cancelled
            if (s.equalsIgnoreCase("list")) { listAlbums(); continue; } // Show table, then re-prompt
            try { oldRelease = java.sql.Date.valueOf(s.trim()); break; } // strict parse
            catch (IllegalArgumentException iae) { System.out.println("Invalid date format. Use YYYY-MM-DD."); }
        }

        // Fetch current album values
        final String sel = "SELECT Title, ReleaseDate FROM Album WHERE Title=? AND ReleaseDate=?";
        String currTitle = null;
        java.sql.Date currRelease = null;
        try (PreparedStatement ps = conn.prepareStatement(sel)) {
            ps.setString(1, oldTitle);
            ps.setDate(2, oldRelease);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("No matching album found.\n");
                    return;
                }
                currTitle = rs.getString("Title");
                currRelease = rs.getDate("ReleaseDate");
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sel);
            SqlErrorHandler(e);
            return;
        }

        // Prompt user for new values
        System.out.print("New Title (Enter to keep '" + currTitle + "', or 'q' to cancel): ");
        String s1 = in.nextLine();
        if (isCancel(s1)) { System.out.println("(Operation cancelled)\n"); return; }
        String newTitle = s1.trim().isEmpty() ? currTitle : s1.trim();

        System.out.print("New ReleaseDate YYYY-MM-DD (Enter to keep " + currRelease + ", or 'q' to cancel): ");
        String s2 = in.nextLine();
        if (isCancel(s2)) { System.out.println("(Operation cancelled)\n"); return; }
        java.sql.Date newRelease;
        if (s2.trim().isEmpty()) newRelease = currRelease;
        else {
            try { newRelease = java.sql.Date.valueOf(s2.trim()); }
            catch (IllegalArgumentException iae) {
                System.out.println("Invalid date format. Use YYYY-MM-DD.\n");
                return;
            }
        }

        // Show summary before committing
        printReview(new String[][]{
                {"Old Title", oldTitle},
                {"Old ReleaseDate", oldRelease.toString()},
                {"New Title", newTitle},
                {"New ReleaseDate", newRelease.toString()}
        });
        if (!confirmProceed("Apply this update?")) return;

        // Execute update
        final String upd = "UPDATE Album SET Title=?, ReleaseDate=? WHERE Title=? AND ReleaseDate=?";
        try (PreparedStatement ps = conn.prepareStatement(upd)) {
            ps.setString(1, newTitle);
            ps.setDate(2, newRelease);
            ps.setString(3, oldTitle);
            ps.setDate(4, oldRelease);
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Album updated.\n" : "No matching album updated.\n");
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + upd);
            SqlErrorHandler(e);
        }
    }


    private void listAlbums() { // SELECT all albums
        final String sql = "SELECT Title, ReleaseDate FROM Album ORDER BY Title, ReleaseDate"; // SQL statement
        final int w1 = 30, w2 = 12; // Column widths for printing
        System.out.printf("%-" + w1 + "s  %-" + w2 + "s%n", "Title", "ReleaseDate"); // Header
        System.out.println("-".repeat(w1 + w2 + 2)); // Rule line

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean any = false;
            while (rs.next()) {
                any = true;
                String title = rs.getString("Title");
                Date release = rs.getDate("ReleaseDate");
                System.out.printf("%-" + w1 + "s  %-" + w2 + "s%n",
                        (title == null ? "" : title),
                        (release == null ? "" : release.toString()));
            }

            if (!any) System.out.println("(no rows)");
            System.out.println();

        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            SqlErrorHandler(e);
        }
    }

    private void searchAlbums() { // Search albums by Title or ReleaseDate
        String term = readLineOrCancel(           "Album Title contains OR ReleaseDate YYYY-MM-DD (type 'list' to list all; 'q' to cancel): ");
        if (term == null) return; // User cancelled
        term = term.trim();

        if (term.equalsIgnoreCase("list")) { // User wants to list all
            listAlbums();
            return;
        }
        if (term.isEmpty()) {
            System.out.println("(Nothing entered. Type 'list' to show all.)\n");
            return;
        }

        boolean byDate = false;
        java.sql.Date d = null;
        try {
            d = java.sql.Date.valueOf(term);
            byDate = true;
        } catch (IllegalArgumentException ignore) {
            // Not a date, treat as text
        }

        final String sql = byDate
                ? "SELECT Title, ReleaseDate FROM Album WHERE ReleaseDate = ? ORDER BY Title, ReleaseDate"
                : "SELECT Title, ReleaseDate FROM Album WHERE Title LIKE ? ORDER BY Title, ReleaseDate";

        final int w1 = 30, w2 = 12; // Column widths
        System.out.printf("%-" + w1 + "s  %-" + w2 + "s%n", "Title", "ReleaseDate"); // Header
        System.out.println("-".repeat(w1 + w2 + 2)); // Rule line

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (byDate) {
                ps.setDate(1, d);
            } else {
                String like = "%" + term + "%";
                ps.setString(1, like);
            }

            try (ResultSet rs = ps.executeQuery()) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    String title = rs.getString("Title");
                    Date release = rs.getDate("ReleaseDate");
                    System.out.printf("%-" + w1 + "s  %-" + w2 + "s%n",
                            (title == null ? "" : title),
                            (release == null ? "" : release.toString()));
                }
                if (!any) System.out.println("(no rows)");
                System.out.println();
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            SqlErrorHandler(e);
        }
    }

    private void deleteAlbum() { //DELETE Album by composite PK. Clear prompts + list affordance.
        String title; //PK part 1
        while (true) { //Loop so user can type 'list' and come back
            String s = readLineOrCancel("Enter Album Title to delete (type 'list' to list albums; or 'q' to cancel): "); //Explicit delete prompt
            if (s == null) return; //User quit.
            if (s.equalsIgnoreCase("list")) { listAlbums(); continue; } //Show current rows, then re-prompt
            if (!s.isBlank()) { title = s; break; } //Got a value
            System.out.println("Value is required. Try again."); //Empty -> reprompt
        }

        java.sql.Date release; //PK part 2
        while (true) { //Same pattern for date
            String s = readLineOrCancel("Enter ReleaseDate YYYY-MM-DD (type 'list' to list albums; or 'q' to cancel): "); //Explicit delete prompt
            if (s == null) return; //User quit.
            if (s.equalsIgnoreCase("list")) { listAlbums(); continue; } //Show table, then re-prompt
            try { release = java.sql.Date.valueOf(s.trim()); break; } //Strict parse
            catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); } //Bad date -> reprompt
        }

        System.out.println("WARNING: Deleting may cascade to related rows (ProducedBy/RecordedBy/Has)."); //Cascade reminder
        printReview(new String[][]{ //Display summary for user before committing.
                {"Title", title},
                {"ReleaseDate", release.toString()}
        });
        if (!confirmProceed("Delete this album?")) return; //Require user confirmation.

        final String sql = "DELETE FROM Album WHERE Title=? AND ReleaseDate=?"; //SQL statement using composite PK
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepared statement for delete
            ps.setString(1, title); //Bind Title
            ps.setDate(2, release); //Bind ReleaseDate
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Album deleted.\n" : "No matching album (0 rows deleted).\n"); //User feedback print
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            SqlErrorHandler(e); //User-friendly hints
        }
    }


    private void songsMenu() { //Song submenu with full SQL methods
        while (true) {
            System.out.println("-- Songs --");
            System.out.println("1) Add song");
            System.out.println("2) Edit song");
            System.out.println("3) List songs");
            System.out.println("4) Search songs");
            System.out.println("5) Delete song");
            System.out.println("0) Back");
            System.out.print("Choose: ");
            String c = in.nextLine().trim();
            System.out.println();
            switch (c) {
                case "1" -> addSong();
                case "2" -> editSong();
                case "3" -> listSongs();
                case "4" -> searchSongs();
                case "5" -> deleteSong();
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    //Songs SQL methods
    private void addSong() { //INSERT Song row. Primary composite key: Title + ReleaseDate. Optional: SongWriter, Duration.
        String title = readNonEmptyOrCancel("Song Title"); //Primary key part 1
        if (title == null) return;

        java.sql.Date release = readDateOrCancel("Song ReleaseDate"); //Primary key part 2
        if (release == null) return;

        System.out.print("Songwriter (optional; Enter = NULL; or 'q' to cancel): "); //Optional songwriter
        String swInput = in.nextLine(); //Raw input
        if (isCancel(swInput)) { System.out.println("(Operation cancelled)\n"); return; } //Allow cancel
        String songWriter = swInput.trim().isEmpty() || swInput.equalsIgnoreCase("null") ? null : swInput.trim(); //Normalize

        System.out.print("Duration (optional; format HH:MM:SS; Enter = NULL; or 'q' to cancel): "); //Optional duration
        String durInput = in.nextLine(); //Raw input
        if (isCancel(durInput)) { System.out.println("(Operation cancelled)\n"); return; } //Allow cancel
        java.sql.Time duration = null; //Nullable
        if (!durInput.trim().isEmpty() && !durInput.equalsIgnoreCase("null")) { //Only parse if non-empty and not "null"
            try { duration = java.sql.Time.valueOf(durInput.trim()); } //Parse to HH:MM:SS
            catch (IllegalArgumentException e) { System.out.println("Invalid time format. Use HH:MM:SS.\n"); return; } //Bad time -> abort
        }

        printReview(new String[][]{ //Display summary for user before committing.
                {"Title", title},
                {"ReleaseDate", release.toString()},
                {"Songwriter", songWriter == null ? "" : songWriter},
                {"Duration", duration == null ? "" : duration.toString()}
        });
        if (!confirmProceed("Insert this song?")) return; //Require confirmation

        final String insertSong = "INSERT INTO Song (Title, ReleaseDate, SongWriter, Duration) VALUES (?, ?, ?, ?)"; //Insert SQL
        try (PreparedStatement ps = conn.prepareStatement(insertSong)) { //Prepared statement
            ps.setString(1, title); //Bind Title
            ps.setDate(2, release); //Bind ReleaseDate
            if (songWriter == null) ps.setNull(3, Types.VARCHAR); else ps.setString(3, songWriter); //Bind Songwriter/NULL
            if (duration == null)  ps.setNull(4, Types.TIME);     else ps.setTime(4, duration);     //Bind Duration/NULL
            int rows = ps.executeUpdate(); //Execute insert
            System.out.println(rows == 1 ? "Song inserted.\n" : "No rows inserted.\n"); //Feedback
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + insertSong); //Show attempted SQL
            SqlErrorHandler(e); //Hints
            return; //Stop wizard on song insert failure
        }

        // --- Link to Artist (PerformedBy) ---
        System.out.print("Link this song to an Artist now? [y/N]: "); //Offer link step
        String linkArtistAns = in.nextLine().trim(); //Read answer
        if (linkArtistAns.equalsIgnoreCase("y") || linkArtistAns.equalsIgnoreCase("yes")) { //If yes…
            String aStage = null; //StageName holder
            // StageName prompt with list affordance
            while (true) { //Loop to allow 'list' or re-entry
                System.out.print("Artist StageName (type 'list' to list artists; or 'q' to skip): "); //Plain prompt (no helper -> no duplicate text)
                String s = in.nextLine().trim(); //Raw input
                if (s.equalsIgnoreCase("q")) { aStage = null; break; } //Skip link
                if (s.equalsIgnoreCase("list")) { listArtists(); continue; } //Show list then re-prompt
                if (!s.isBlank()) { aStage = s; break; } //Got a value
                System.out.println("Value is required. Try again."); //Empty -> re-prompt
            }

            if (aStage != null) { //Only continue if not skipped
                java.sql.Date aDebut = null; //Debut date holder
                while (true) { //Loop for date with re-prompt
                    System.out.print("Artist DebutDate YYYY-MM-DD (or 'q' to skip): "); //Plain prompt
                    String s = in.nextLine().trim(); //Raw input
                    if (s.equalsIgnoreCase("q")) { aDebut = null; break; } //Skip link
                    try { aDebut = java.sql.Date.valueOf(s); break; } //Strict parse
                    catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); } //Bad date
                }

                if (aDebut != null) { //Only try link if we have both parts
                    // Pre-check existence of the artist (FK)
                    final String chkArtist = "SELECT 1 FROM Artist WHERE StageName=? AND DebutDate=?"; //Existence check
                    boolean artistExists = false; //Flag
                    try (PreparedStatement check = conn.prepareStatement(chkArtist)) { //Prepared check
                        check.setString(1, aStage); //Bind StageName
                        check.setDate(2, aDebut);   //Bind DebutDate
                        try (ResultSet rs = check.executeQuery()) { artistExists = rs.next(); } //Exists if any row
                    } catch (SQLException e) {
                        System.err.println("SQL attempted: " + chkArtist); //Show attempted SQL
                        SqlErrorHandler(e); //Hints
                    }

                    if (!artistExists) { //No artist found -> instruct user clearly
                        System.out.println("Artist not found. Add it first (Artists -> Add artist), then link later via Songs.\n"); //Clear guidance with arrows
                    } else {
                        final String insPB = "INSERT INTO PerformedBy (SongTitle, SongDate, ArtistName, ArtistDebut) VALUES (?, ?, ?, ?)"; //Link SQL
                        try (PreparedStatement ps = conn.prepareStatement(insPB)) { //Prepared statement
                            ps.setString(1, title);  //Bind SongTitle
                            ps.setDate(2, release);  //Bind SongDate
                            ps.setString(3, aStage); //Bind ArtistName
                            ps.setDate(4, aDebut);   //Bind ArtistDebut
                            ps.executeUpdate(); //Execute link
                            System.out.println("Linked to artist.\n"); //Feedback
                        } catch (SQLException e) {
                            System.err.println("SQL attempted: " + insPB); //Show attempted SQL
                            SqlErrorHandler(e); //Hints
                        }
                    }
                }
            }
        }

        // --- Add to Album (Has) ---
        System.out.print("Add this song to an Album (track) now? [y/N]: "); //Offer track link
        String linkAlbumAns = in.nextLine().trim(); //Read answer
        if (linkAlbumAns.equalsIgnoreCase("y") || linkAlbumAns.equalsIgnoreCase("yes")) { //If yes…
            String alTitle = null; //Album title
            while (true) { //Loop to allow 'list'
                System.out.print("Album Title (type 'list' to list albums; or 'q' to skip): "); //Plain prompt
                String s = in.nextLine().trim(); //Raw input
                if (s.equalsIgnoreCase("q")) { alTitle = null; break; } //Skip
                if (s.equalsIgnoreCase("list")) { listAlbums(); continue; } //List then re-prompt
                if (!s.isBlank()) { alTitle = s; break; } //Value ok
                System.out.println("Value is required. Try again."); //Empty
            }

            if (alTitle != null) { //Continue only if not skipped
                java.sql.Date alRelease = null; //Album date
                while (true) { //Date loop
                    System.out.print("Album ReleaseDate YYYY-MM-DD (or 'q' to skip): "); //Plain prompt
                    String s = in.nextLine().trim(); //Raw input
                    if (s.equalsIgnoreCase("q")) { alRelease = null; break; } //Skip
                    try { alRelease = java.sql.Date.valueOf(s); break; } //Parse
                    catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); } //Bad date
                }

                Integer track = null; //Track number
                while (alRelease != null) { //Only ask for track if album date present
                    String s = readLineOrCancel("TrackNumber (positive integer; or 'q' to skip): "); //Use helper to allow cancel/skip
                    if (s == null) { track = null; break; } //Skip
                    try {
                        int t = Integer.parseInt(s.trim()); //Parse int
                        if (t <= 0) { System.out.println("TrackNumber must be positive."); continue; } //Validate positive
                        track = t; break; //OK
                    } catch (NumberFormatException nfe) { System.out.println("Invalid integer. Try again."); } //Bad int
                }

                if (alRelease != null && track != null) { //Have all album link parts
                    // Pre-check album exists (FK)
                    final String chkAlbum = "SELECT 1 FROM Album WHERE Title=? AND ReleaseDate=?"; //Existence check
                    boolean albumExists = false; //Flag
                    try (PreparedStatement check = conn.prepareStatement(chkAlbum)) { //Prepared check
                        check.setString(1, alTitle);  //Bind Title
                        check.setDate(2, alRelease);  //Bind ReleaseDate
                        try (ResultSet rs = check.executeQuery()) { albumExists = rs.next(); } //Exists?
                    } catch (SQLException e) {
                        System.err.println("SQL attempted: " + chkAlbum); //Show attempted SQL
                        SqlErrorHandler(e); //Hints
                    }

                    if (!albumExists) { //No album -> instruct user
                        System.out.println("Album not found. Add it first (Albums -> Add album), then link later via Songs.\n"); //Clear guidance with arrows
                    } else {
                        final String insHas = "INSERT INTO Has (AlbumTitle, AlbumDate, SongTitle, SongDate, TrackNumber) VALUES (?, ?, ?, ?, ?)"; //Link SQL
                        try (PreparedStatement ps = conn.prepareStatement(insHas)) { //Prepared statement
                            ps.setString(1, alTitle);   //Bind AlbumTitle
                            ps.setDate(2, alRelease);   //Bind AlbumDate
                            ps.setString(3, title);     //Bind SongTitle
                            ps.setDate(4, release);     //Bind SongDate
                            ps.setInt(5, track);        //Bind TrackNumber
                            ps.executeUpdate(); //Execute link
                            System.out.println("Added to album (track).\n"); //Feedback
                        } catch (SQLException e) {
                            System.err.println("SQL attempted: " + insHas); //Show attempted SQL
                            SqlErrorHandler(e); //Hints
                        }
                    }
                }
            }
        }

        // --- Tag with Genre (BelongsTo) ---
        System.out.print("Tag this song with a Genre now? [y/N]: "); //Offer tag step
        String tagAns = in.nextLine().trim(); //Read answer
        if (tagAns.equalsIgnoreCase("y") || tagAns.equalsIgnoreCase("yes")) { //If yes…
            System.out.print("Genre Name (or 'q' to skip): "); //Plain prompt (no list yet, to avoid dependency)
            String g = in.nextLine().trim(); //Raw input
            if (!g.equalsIgnoreCase("q") && !g.isBlank()) { //Proceed if not skipped
                // Pre-check genre exists (FK)
                final String chkGenre = "SELECT 1 FROM Genre WHERE Name=?"; //Existence check
                boolean genreExists = false; //Flag
                try (PreparedStatement check = conn.prepareStatement(chkGenre)) { //Prepared check
                    check.setString(1, g); //Bind Name
                    try (ResultSet rs = check.executeQuery()) { genreExists = rs.next(); } //Exists?
                } catch (SQLException e) {
                    System.err.println("SQL attempted: " + chkGenre); //Show attempted SQL
                    SqlErrorHandler(e); //Hints
                }

                if (!genreExists) { //No genre -> instruct user
                    System.out.println("Genre not found. Add it first (Genres -> Add genre), then tag later via Songs.\n"); //Clear guidance with arrows
                } else {
                    final String insBelongs = "INSERT INTO BelongsTo (SongTitle, SongDate, GenreName) VALUES (?, ?, ?)"; //Tag SQL
                    try (PreparedStatement ps = conn.prepareStatement(insBelongs)) { //Prepared statement
                        ps.setString(1, title);   //Bind SongTitle
                        ps.setDate(2, release);   //Bind SongDate
                        ps.setString(3, g);       //Bind GenreName
                        ps.executeUpdate(); //Execute tag
                        System.out.println("Tagged with genre.\n"); //Feedback
                    } catch (SQLException e) {
                        System.err.println("SQL attempted: " + insBelongs); //Show attempted SQL
                        SqlErrorHandler(e); //Hints
                    }
                }
            }
        }
    }

    private void editSong() { //UPDATE Song row by composite PK
        String oldTitle; //PK part 1
        while (true) { //Loop so user can type 'list' and then re-prompt
            String s = readLineOrCancel("Enter Song Title to edit (type 'list' to list all; or 'q' to cancel): "); //Prompt with list/cancel help
            if (s == null) return; //User cancelled
            if (s.equalsIgnoreCase("list")) { listSongs(); continue; } //Show all songs then re-prompt
            if (!s.isBlank()) { oldTitle = s.trim(); break; } //Got a non-empty title
            System.out.println("Value is required. Try again."); //Empty input -> re-prompt
        }

        java.sql.Date oldRelease; //PK part 2
        while (true) { //Loop so user can type 'list' and then re-prompt
            String s = readLineOrCancel("Enter ReleaseDate YYYY-MM-DD (type 'list' to list all; or 'q' to cancel): "); //Prompt with list/cancel help
            if (s == null) return; //User cancelled
            if (s.equalsIgnoreCase("list")) { listSongs(); continue; } //Show all songs then re-prompt
            try { oldRelease = java.sql.Date.valueOf(s.trim()); break; } //Strict date parse
            catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); } //Bad date -> re-prompt
        }

        final String sel = "SELECT Title, ReleaseDate, Songwriter, Duration FROM Song WHERE Title=? AND ReleaseDate=?"; //Select current row
        String currWriter = null; //Current songwriter (nullable)
        java.sql.Time currDuration = null; //Current duration (nullable)
        try (PreparedStatement ps = conn.prepareStatement(sel)) { //Prepare select
            ps.setString(1, oldTitle); //Bind title
            ps.setDate(2, oldRelease); //Bind release date
            try (ResultSet rs = ps.executeQuery()) { //Execute
                if (!rs.next()) { //No match
                    System.out.println("No matching song found.\n"); //Notify user
                    return; //Exit
                }
                currWriter = rs.getString("Songwriter"); //Read songwriter
                currDuration = rs.getTime("Duration"); //Read duration
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sel); //Show attempted SQL
            SqlErrorHandler(e); //Friendly diagnostics
            return; //Exit on error
        }

        // Title
        System.out.print("New Song Title (Current: '" + oldTitle + "'. Enter SAME value to keep, or 'q' to cancel): "); //Prompt next title
        String s1 = in.nextLine().trim(); //Read input
        if (isCancel(s1)) { System.out.println("(Operation cancelled)\n"); return; } //Allow cancel
        if (s1.isEmpty()) { System.out.println("You must enter a value (cannot be empty).\n"); return; } //Require non-empty
        String newTitle = s1; //Assign new title (can be same as old)

        // Release Date
        System.out.print("New ReleaseDate YYYY-MM-DD (Current: " + oldRelease + ". Enter SAME value to keep, or 'q' to cancel): "); //Prompt date
        String s2 = in.nextLine().trim(); //Read input
        if (isCancel(s2)) { System.out.println("(Operation cancelled)\n"); return; } //Allow cancel
        java.sql.Date newRelease; //Holder for new date
        try { newRelease = java.sql.Date.valueOf(s2); } //Strict parse
        catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD.\n"); return; } //Bad date -> abort

        // Songwriter
        String writerPrompt = (currWriter == null ? "NULL" : "'" + currWriter + "'"); //Build display of current value
        System.out.print("New Songwriter (Current: " + writerPrompt + ". Enter SAME value to keep, 'NULL' to keep/set NULL, or 'q' to cancel): "); //Prompt writer
        String s3 = in.nextLine().trim(); //Read input
        if (isCancel(s3)) { System.out.println("(Operation cancelled)\n"); return; } //Allow cancel
        String newWriter = s3.equalsIgnoreCase("NULL") ? null : s3; //Allow explicit NULL

        // Duration
        String durationPrompt = (currDuration == null ? "NULL" : currDuration.toString()); //Build display of current duration
        System.out.print("New Duration HH:MM:SS (Current: " + durationPrompt + ". Enter SAME value to keep, 'NULL' to keep/set NULL, or 'q' to cancel): "); //Prompt duration
        String s4 = in.nextLine().trim(); //Read input
        if (isCancel(s4)) { System.out.println("(Operation cancelled)\n"); return; } //Allow cancel
        java.sql.Time newDuration; //Holder for new duration
        if (s4.equalsIgnoreCase("NULL")) { newDuration = null; } //Allow explicit NULL
        else {
            try { newDuration = java.sql.Time.valueOf(s4); } //Strict HH:MM:SS parse
            catch (IllegalArgumentException iae) { System.out.println("Invalid time format. Use HH:MM:SS.\n"); return; } //Bad time -> abort
        }

        printReview(new String[][]{ //Display summary for confirmation
                {"Old Title", oldTitle},
                {"Old ReleaseDate", oldRelease.toString()},
                {"Old Songwriter", currWriter == null ? "" : currWriter},
                {"Old Duration", currDuration == null ? "" : currDuration.toString()},
                {"New Title", newTitle},
                {"New ReleaseDate", newRelease.toString()},
                {"New Songwriter", newWriter == null ? "" : newWriter},
                {"New Duration", newDuration == null ? "" : newDuration.toString()}
        });

        if (!confirmProceed("Apply this update?")) return; //Require user confirmation

        final String upd = "UPDATE Song SET Title=?, ReleaseDate=?, Songwriter=?, Duration=? WHERE Title=? AND ReleaseDate=?"; //Update statement
        try (PreparedStatement ps = conn.prepareStatement(upd)) { //Prepare update
            ps.setString(1, newTitle); //Bind new title
            ps.setDate(2, newRelease); //Bind new date
            if (newWriter == null) ps.setNull(3, Types.VARCHAR); else ps.setString(3, newWriter); //Bind writer or NULL
            if (newDuration == null) ps.setNull(4, Types.TIME); else ps.setTime(4, newDuration); //Bind duration or NULL
            ps.setString(5, oldTitle); //Bind PK: old title
            ps.setDate(6, oldRelease); //Bind PK: old date
            int rows = ps.executeUpdate(); //Execute update
            System.out.println(rows == 1 ? "Song updated.\n" : "No matching row updated.\n"); //Report result
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + upd); //Show attempted SQL
            SqlErrorHandler(e); //Friendly diagnostics
        }
    }


    private void listSongs() {
        String sql = "SELECT Title, ReleaseDate, Songwriter, Duration FROM Song ORDER BY Title, ReleaseDate";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean any = false;
            int w1 = 20, w2 = 12, w3 = 20, w4 = 10; // column widths

            System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s  %-" + w4 + "s%n",
                    "Title", "ReleaseDate", "Songwriter", "Duration");
            System.out.println("---------------------------------------------------------------------");

            while (rs.next()) {
                any = true;
                String title = rs.getString("Title");
                java.sql.Date release = rs.getDate("ReleaseDate");
                String songwriter = rs.getString("Songwriter");
                java.sql.Time duration = rs.getTime("Duration");

                System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s  %-" + w4 + "s%n",
                        (title == null ? "" : title),
                        (release == null ? "" : release.toString()),
                        (songwriter == null ? "" : songwriter),
                        (duration == null ? "" : duration.toString()));
            }

            if (!any) System.out.println("(no rows)\n");
            else System.out.println();

        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            SqlErrorHandler(e);
        }
    }

    private void searchSongs() { // Search songs by Title, ReleaseDate, or both
        String term = readLineOrCancel(
                "Search by Song Title, ReleaseDate (YYYY-MM-DD), or both (Title,Date).\n" +
                        "Type 'list' to list all; 'q' to cancel: ");
        if (term == null) return; // User cancelled
        term = term.trim();

        if (term.equalsIgnoreCase("list")) { // User wants to list all
            listSongs();
            return;
        }
        if (term.isEmpty()) {
            System.out.println("(Nothing entered. Type 'list' to show all.)\n");
            return;
        }

        boolean byDate = false, byTitle = false, both = false;
        java.sql.Date d = null;
        String titleTerm = null;

        // Check if user entered both title and date separated by comma
        if (term.contains(",")) {
            String[] parts = term.split(",", 2);
            titleTerm = parts[0].trim();
            try {
                d = java.sql.Date.valueOf(parts[1].trim());
                byDate = true;
                byTitle = true;
                both = true;
            } catch (IllegalArgumentException iae) {
                System.out.println("Invalid date format. Use YYYY-MM-DD.\n");
                return;
            }
        } else {
            // Try parsing as date
            try {
                d = java.sql.Date.valueOf(term);
                byDate = true;
            } catch (IllegalArgumentException ignore) {
                // Not a date, treat as title
                titleTerm = term;
                byTitle = true;
            }
        }

        final String sql;
        if (both) {
            sql = "SELECT Title, ReleaseDate, Songwriter, Duration " +
                    "FROM Song WHERE Title = ? AND ReleaseDate = ? " +
                    "ORDER BY Title, ReleaseDate";
        } else if (byDate) {
            sql = "SELECT Title, ReleaseDate, Songwriter, Duration " +
                    "FROM Song WHERE ReleaseDate = ? " +
                    "ORDER BY Title, ReleaseDate";
        } else { // byTitle
            sql = "SELECT Title, ReleaseDate, Songwriter, Duration " +
                    "FROM Song WHERE Title LIKE ? " +
                    "ORDER BY Title, ReleaseDate";
        }

        final int w1 = 30, w2 = 12, w3 = 20, w4 = 10; // Column widths
        System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s  %-" + w4 + "s%n",
                "Title", "ReleaseDate", "Songwriter", "Duration");
        System.out.println("-".repeat(w1 + w2 + w3 + w4 + 6));

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (both) {
                ps.setString(1, titleTerm);
                ps.setDate(2, d);
            } else if (byDate) {
                ps.setDate(1, d);
            } else { // byTitle
                ps.setString(1, "%" + titleTerm + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    String title = rs.getString("Title");
                    Date release = rs.getDate("ReleaseDate");
                    String writer = rs.getString("Songwriter");
                    Time duration = rs.getTime("Duration");

                    System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s  %-" + w4 + "s%n",
                            (title == null ? "" : title),
                            (release == null ? "" : release.toString()),
                            (writer == null ? "" : writer),
                            (duration == null ? "" : duration.toString()));
                }
                if (!any) System.out.println("(no rows)");
                System.out.println();
            }

        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            SqlErrorHandler(e);
        }
    }

    private void deleteSong() { //DELETE Song by composite PK. Clear prompts + list affordance.
        // Ask for Title with option to list or cancel
        String title; //PK part 1
        while (true) { //Loop so user can type 'list' and come back
            String s = readLineOrCancel("Enter Song Title to delete (type 'list' to list songs; or 'q' to cancel): "); //Explicit delete prompt
            if (s == null) return; //User quit.
            if (s.equalsIgnoreCase("list")) { listSongs(); continue; } //Show current rows, then re-prompt
            if (!s.isBlank()) { title = s; break; } //Got a value
            System.out.println("Value is required. Try again."); //Empty -> reprompt
        }

        // Ask for ReleaseDate with option to list or cancel
        java.sql.Date release; //PK part 2
        while (true) { //Same pattern for date
            String s = readLineOrCancel("Enter ReleaseDate YYYY-MM-DD (type 'list' to list songs; or 'q' to cancel): "); //Explicit delete prompt
            if (s == null) return; //User quit.
            if (s.equalsIgnoreCase("list")) { listSongs(); continue; } //Show table, then re-prompt
            try { release = java.sql.Date.valueOf(s.trim()); break; } //Strict parse
            catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); } //Bad date -> reprompt
        }

        // Warn about cascades and confirm
        System.out.println("WARNING: Deleting may cascade to related rows (PerformedBy/Has/BelongsTo)."); //Cascade reminder
        printReview(new String[][]{ //Display summary for user before committing.
                {"Title", title},
                {"ReleaseDate", release.toString()}
        });
        if (!confirmProceed("Delete this song?")) return; //Require user confirmation.

        // Execute DELETE
        final String sql = "DELETE FROM Song WHERE Title = ? AND ReleaseDate = ?"; //SQL statement using composite PK
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepared statement for delete
            ps.setString(1, title); //Bind Title
            ps.setDate(2, release); //Bind ReleaseDate
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Song deleted.\n" : "No matching song (0 rows deleted).\n"); //User feedback print
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            SqlErrorHandler(e); //User-friendly hints
        }
    }


    private void producersMenu() { //Placeholder submenu for Producer.
        while (true) {
            System.out.println("-- Producers --");
            System.out.println("1) Add producer");
            System.out.println("2) Edit producer");
            System.out.println("3) List producers");
            System.out.println("4) Search producers");
            System.out.println("5) Delete producer");
            System.out.println("0) Back");
            System.out.print("Choose: ");
            String c = in.nextLine().trim(); //Read in input and trim.
            System.out.println(); //Spacing line.
            switch (c) { //Switch to based on user selection
                case "1" -> addProducer();
                case "2" -> editProducer();
                case "3" -> listProducers();
                case "4" -> searchProducers();
                case "5" -> deleteProducer();
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void addProducer() {
        String name = readNonEmptyOrCancel("Producer Name");
        if (name == null) return;

        final String sql = "INSERT INTO Producer (Name) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.executeUpdate();
            System.out.println("Producer added.\n");
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            SqlErrorHandler(e);
        }
    }

    private void editProducer() { //UPDATE Producer row by PK (Name)
        String oldName; //Hold current producer name (PK)
        while (true) { //Loop so user can type 'list' and then re-prompt
            String s = readLineOrCancel("Enter Producer Name to edit (type 'list' to list all; or 'q' to cancel): "); //Prompt with list/cancel help
            if (s == null) return; //User cancelled
            if (s.equalsIgnoreCase("list")) { listProducers(); continue; } //Show all producers then re-prompt
            if (!s.isBlank()) { oldName = s.trim(); break; } //Got a non-empty name -> proceed
            System.out.println("Value is required. Try again."); //Empty input -> re-prompt
        }

        // Check if producer exists
        final String checkSql = "SELECT Name FROM Producer WHERE Name = ?"; //SQL to verify row exists
        String currentName = null; //Holder for current value
        try (PreparedStatement check = conn.prepareStatement(checkSql)) { //Prepare existence check
            check.setString(1, oldName); //Bind PK
            try (ResultSet rs = check.executeQuery()) { //Execute query
                if (!rs.next()) { //No row found
                    System.out.println("Producer not found.\n"); //Notify user
                    return; //Exit early
                }
                currentName = rs.getString("Name"); //Read current name
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + checkSql); //Show attempted SQL
            SqlErrorHandler(e); //Friendly diagnostics
            return; //Exit on error
        }

        // Prompt in EditSongs style
        System.out.print("New Name (Current: '" + currentName + "'. Enter SAME value to keep, or 'q' to cancel): "); //Prompt for new value
        String newName = in.nextLine().trim(); //Read input
        if (isCancel(newName)) { System.out.println("(Operation cancelled)\n"); return; } //Allow cancel
        if (newName.isEmpty()) { System.out.println("(No input entered. Operation cancelled)\n"); return; } //Require non-empty

        // Review before updating
        printReview(new String[][]{ //Show summary for confirmation
                {"Old Name", currentName},
                {"New Name", newName}
        });
        if (!confirmProceed("Update this producer?")) return; //Ask for confirmation

        final String sql = "UPDATE Producer SET Name = ? WHERE Name = ?"; //Update statement
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepare update
            ps.setString(1, newName); //Bind new value
            ps.setString(2, oldName); //Bind old PK
            int rows = ps.executeUpdate(); //Execute update
            System.out.println(rows == 1 ? "Producer updated.\n" : "No matching producer.\n"); //Report result
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            SqlErrorHandler(e); //Friendly diagnostics
        }
    }


    private void listProducers() {
        final String sql = "SELECT Name FROM Producer ORDER BY Name";
        final int w1 = 30; // column width for printing

        System.out.printf("%-" + w1 + "s%n", "Name"); // Header
        System.out.println("-".repeat(w1)); // Rule line

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean any = false;
            while (rs.next()) {
                any = true;
                String name = rs.getString("Name");
                System.out.printf("%-" + w1 + "s%n", name == null ? "" : name);
            }
            if (!any) System.out.println("(no rows)");
            System.out.println();

        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            SqlErrorHandler(e);
        }
    }

    private void searchProducers() {
        String term = readLineOrCancel(
                "Producer Name contains (type 'list' to list all; 'q' to cancel): ");
        if (term == null) return; // user canceled
        term = term.trim();

        if (term.equalsIgnoreCase("list")) {
            listProducers();
            return;
        }
        if (term.isEmpty()) {
            System.out.println("(Nothing entered. Type 'list' to show all.)\n");
            return;
        }

        final String sql = "SELECT Name FROM Producer WHERE Name LIKE ? ORDER BY Name";
        final int w1 = 30; // column width
        System.out.printf("%-" + w1 + "s%n", "Name"); // header
        System.out.println("-".repeat(w1)); // rule line

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + term + "%";
            ps.setString(1, like);

            try (ResultSet rs = ps.executeQuery()) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    String name = rs.getString("Name");
                    System.out.printf("%-" + w1 + "s%n", name == null ? "" : name);
                }
                if (!any) System.out.println("(no rows)");
                System.out.println();
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            SqlErrorHandler(e);
        }
    }

    private void deleteProducer() { //DELETE Producer by PK. Clear prompt + list affordance.
        String name; //PK (single column)
        while (true) { //Loop so user can type 'list' and come back
            String s = readLineOrCancel("Enter Producer Name to delete (type 'list' to list producers; or 'q' to cancel): "); //Explicit delete prompt
            if (s == null) return; //User quit.
            if (s.equalsIgnoreCase("list")) { listProducers(); continue; } //Show current rows, then re-prompt
            if (!s.isBlank()) { name = s; break; } //Got a value
            System.out.println("Value is required. Try again."); //Empty -> reprompt
        }

        System.out.println("WARNING: Deleting may cascade to related rows (ProducedBy)."); //Cascade reminder
        printReview(new String[][]{ //Display summary for user before committing.
                {"Name", name}
        });
        if (!confirmProceed("Delete this producer?")) return; //Require user confirmation.

        final String sql = "DELETE FROM Producer WHERE Name = ?"; //SQL statement
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepared statement for delete
            ps.setString(1, name); //Bind Name
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Producer deleted.\n" : "No matching producer (0 rows deleted).\n"); //User feedback print
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            SqlErrorHandler(e); //User-friendly hints
        }
    }


    private void genresMenu() { //Placeholder submenu for Genre
        while (true) {
            System.out.println("-- Genres --");
            System.out.println("1) Add genre");
            System.out.println("2) Edit genre");
            System.out.println("3) List genres");
            System.out.println("4) Search genres");
            System.out.println("5) Delete genre");
            System.out.println("0) Back");
            System.out.print("Choose: ");
            String c = in.nextLine().trim(); //Read in input and trim.
            System.out.println(); //Spacing line.
            switch (c) { //Switch to based on user selection
                case "1", "2", "3", "4", "5" -> System.out.println("Need to implement.");
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void relationshipsMenu() { //Placeholder submenu for relationship tables.
        while (true) {
            System.out.println("-- Relationships --");
            System.out.println("1) ProducedBy");
            System.out.println("2) RecordedBy");
            System.out.println("3) PerformedBy");
            System.out.println("4) Has (album tracks)");
            System.out.println("5) BelongsTo (song genres)");
            System.out.println("0) Back");
            System.out.print("Choose: ");
            String c = in.nextLine().trim(); //Read in input and trim.
            System.out.println(); //Spacing line.
            switch (c) { //Switch to based on user selection
                case "1", "2", "3", "4", "5" -> System.out.println("Need to implement.");
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void queriesMenu() { //Placeholder submenu for prebuilt queries.
        while (true) {
            System.out.println("-- Prebuilt queries --");
            System.out.println("1) List all artists");
            System.out.println("2) List all albums");
            System.out.println("3) Songs by artist");
            System.out.println("4) Album tracklist");
            System.out.println("5) Songs in genre");
            System.out.println("6) Song count per artist");
            System.out.println("7) Albums by producer");
            System.out.println("0) Back");
            System.out.print("Choose: ");
            String c = in.nextLine().trim(); //Read in input and trim.
            System.out.println(); //Spacing line.
            switch (c) { //Switch to based on user selection
                case "1", "2", "3", "4", "5", "6", "7" -> System.out.println("Need to implement.");
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void utilitiesMenu() { //Utilities for diagnostics
        while (true) {
            System.out.println("-- Utilities --");
            System.out.println("1) DBConnCheck (isValid + SELECT 1)");
            System.out.println("2) Show current schema");
            System.out.println("3) Use schema (set current catalog)");
            System.out.println("4) List tables in current schema");
            System.out.println("5) Server & driver info");
            System.out.println("0) Back");
            System.out.print("Choose: ");
            String c = in.nextLine().trim(); //Read in input and trim.
            System.out.println(); //Spacing line.
            switch (c) { //Switch to based on user selection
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

    //Diagnotics menu selections.
    private void dbConnCheck() { //Check current Database connection.
        try {
            boolean valid = conn.isValid(2); //Validate connection with 2-second timeout.
            System.out.println("isValid: " + valid); //Print the result.
        } catch (SQLException e) { //If isValid itself errors out.
            System.err.println("Error during connection validity check (isValid)."); //Summary message.
            SqlErrorHandler(e); //SQL diagnostics
            return;
        }


//Server query
        final String sql = "SELECT 1"; //Minimal query that returns a single row/column.
        try (PreparedStatement ps = conn.prepareStatement(sql); //Prepared statement for auto-close.
             ResultSet rs = ps.executeQuery()) { //Execute and get results.
            if (rs.next()) { //Move to row 1 if present.
                System.out.println("Round-trip query OK (" + rs.getInt(1) + ") "); //Print value (should be 1) + blank line.
            }
        } catch (SQLException e) { //Any SQL failure executing query.
            System.err.println("Error executing DB connection check."); //Summary message.
            System.err.println("SQL attempted: " + sql);
            SqlErrorHandler(e); //Detailed diagnostics + include the attempted SQL.
        }
    }

    private void showSchema() { //Show the current schema for the jdbc connection.
        try {
            String catalog = conn.getCatalog(); //Get current selected schema.
            System.out.println("Current schema: " + (catalog == null ? "(none)" : catalog) + " "); //Print name or none if null.
        } catch (SQLException e) { SqlErrorHandler(e); } //User friendly messaging for error.
    }

    private void useSchema() { //Change the current schema for the jdbc connection.
        System.out.print("Schema name (e.g., Music Stream): "); //User entry prompt.
        String schema = in.nextLine().trim(); //Read user input and trim.
        try {
            conn.setCatalog(schema); //MySQL: set the default database for this connection
            System.out.println("Now using schema: " + schema + " "); //Verify schema entered.
        } catch (SQLException e) { SqlErrorHandler(e); } //User friendly messaging for error.
    }

    private void listTables() { //List the tables available in the current schema with the connection.
        final String sql = "SELECT TABLE_NAME FROM information_schema.TABLES WHERE TABLE_SCHEMA = ? ORDER BY TABLE_NAME"; //SQL query to get table names.
        try {
            String schema = conn.getCatalog(); //Get current selected schema.
            if (schema == null || schema.isBlank()) { //Check for null schema.
                System.out.println("No current schema set. Choose 'Use schema' first.");  //User friendly messaging for error.
                return;
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) { //Create prepared statement for the query.
                ps.setString(1, schema); //Bind current schema.
                try (ResultSet rs = ps.executeQuery()) {
                    List<String> names = new ArrayList<>(); //Store table names in list.
                    while (rs.next()) names.add(rs.getString(1)); //While loop to read table names.
                    if (names.isEmpty()) { //Check for no tables in the schema.
                        System.out.println("(no tables in schema '" + schema + "') "); //User friendly messaging for error.
                    } else {
                        System.out.println("Tables in '" + schema + "':"); //Print header
                        for (String t : names) System.out.println(" - " + t); //Print out table names.
                        System.out.println(); //Spacing line.
                    }
                }
            }
        } catch (SQLException e) { System.err.println("SQL attempted: " + sql); //jdbc error messaging/handling.
            SqlErrorHandler(e); }
    }


    private void info() { //Display driver and database info.
        try {
            DatabaseMetaData md = conn.getMetaData();
            System.out.println("Driver : " + md.getDriverName() + " " + md.getDriverVersion());
            System.out.println("DBMS : " + md.getDatabaseProductName() + " " + md.getDatabaseProductVersion());
            System.out.println("User : " + md.getUserName());
            System.out.println();
        } catch (SQLException e) { SqlErrorHandler(e); }
    }


    /**
     * User friendly error handling print messaging for different SQL error codes.
     * */

    private static void SqlErrorHandler(SQLException e) { //User-friendly sql error explanation method. Prints error message as needed and gives hint to fix.
        System.err.println("SQL error: " + e.getMessage());
        int code = e.getErrorCode();
        String hint = null; //Set hint empty to start.
        switch (code) {
            case 1045: hint = "Auth failed (check username/password & host grants)."; break;
            case 1049: hint = "Unknown database in JDBC URL."; break;
            case 1146: hint = "Table not found (check schema/table names)."; break;
            case 1054: hint = "Column not found (check column names/aliases)."; break;
            case 1062: hint = "Duplicate key (PRIMARY/UNIQUE violation)."; break;
            case 1216: hint = "Foreign key violation: referenced parent row is missing (check foreign keys)."; break;
            case 1217: hint = "Foreign key constraint violation."; break;
            case 2002: hint = "Connect error (local socket/port). Is MySQL running on localhost and port correct?"; break;
            case 2003: hint = "Cannot connect to MySQL (server/host/port)."; break;
            default: //Nothing extra.
        }
        if (hint != null) System.err.println("Hint: " + hint); //Print the hint if code is recognized.
    }

//User Input help methods

    private static boolean isCancel(String s) { //Cancel or back out during entry.
        if (s == null) return true;
        s = s.trim();
        return s.isEmpty() || s.equalsIgnoreCase("q") || s.equalsIgnoreCase("quit")
                || s.equalsIgnoreCase("cancel") || s.equals("0") || s.equalsIgnoreCase("back");
    }

    private String readLineOrCancel(String prompt) { //If user cancels during entry return null.
        System.out.print(prompt);
        String s = in.nextLine();
        if (isCancel(s)) {
            System.out.println("(Operation cancelled)\n");
            return null;
        }
        return s.trim();
    }

    private String readNonEmptyOrCancel(String prompt) { //Allow cancel for non-empty.
        while (true) {
            String s = readLineOrCancel(prompt + " (or 'q' to cancel): ");
            if (s == null) return null;              // user cancelled
            if (!s.isBlank()) return s.trim();       // valid
            System.out.println("Value is required. Try again.");
        }
    }

    private java.sql.Date readDateOrCancel(String prompt) { //Allow cancel for date input issue.
        while (true) {
            String s = readLineOrCancel(prompt + " YYYY-MM-DD (or 'q' to cancel): ");
            if (s == null) return null; // cancelled
            try {
                return java.sql.Date.valueOf(s.trim()); // strict format
            } catch (IllegalArgumentException iae) {
                System.out.println("Invalid date. Use YYYY-MM-DD.");
            }
        }
    }

    private Integer readIntOrCancel(String prompt) { //Allow cancel for integer input issue.
        while (true) {
            String s = readLineOrCancel(prompt + " (or 'q' to cancel): ");
            if (s == null) return null;
            try {
                return Integer.valueOf(s.trim());
            } catch (NumberFormatException nfe) {
                System.out.println("Invalid integer. Try again.");
            }
        }
    }

    private boolean confirmProceed(String message) { //Allow user to confirm entries.
        System.out.print(message + " [y/N]: ");
        String s = in.nextLine().trim();
        boolean ok = s.equalsIgnoreCase("y") || s.equalsIgnoreCase("yes");
        if (!ok) System.out.println("(Operation cancelled)\n");
        return ok;
    }

    private void printReview(String[][] kv) { //Print a review of entries for user for confirmation.
        System.out.println("Review your entry:");
        for (String[] pair : kv) {
            String k = pair[0], v = pair[1];
            System.out.println(" - " + k + ": " + (v == null ? "" : v));
        }
        System.out.println();
    }
}


