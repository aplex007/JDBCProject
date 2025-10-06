package ser322;

import java.sql.*;
import java.util.Scanner;

public class ProducerMenu {
    private final Connection conn;
    private final Scanner in;

    public ProducerMenu(Connection conn, Scanner in) {
        this.conn = conn;
        this.in = in;
    }

    public void show() {
        while (true) {
            System.out.println("-- Producers --");
            System.out.println("1) Add producer");
            System.out.println("2) Edit producer");
            System.out.println("3) List producers");
            System.out.println("4) Search producers");
            System.out.println("5) Delete producer");
            System.out.println("0) Back");
            System.out.print("Choose: ");

            String c = in.nextLine().trim();
            System.out.println();

            switch (c) {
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
    public void addProducer() { addProducer(true); }

    public void addProducer(boolean runLinkWizard) {
        String name =  Utils.readNonEmptyOrCancel(in,"Producer Name");
        if (name == null) return;

        final String sql = "INSERT INTO Producer (Name) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.executeUpdate();
            System.out.println("Producer added.\n");

            if (!runLinkWizard) {
                return;
            }

            //Optional linkage to Album entity
            if(!new RelationshipMenu(conn, in).producerHasAlbum(name)){
                System.out.println("Producer does not have an album linked.");

                //Loop until correct input is received
                while (true) {
                    System.out.print("Do you want to link this producer to an existing album? (y/n): ");
                    String linkAlbum = in.nextLine().trim();
                    System.out.println();

                    if (linkAlbum.equalsIgnoreCase("y")) {
                        String albumTitle = Utils.readNonEmptyOrCancel(in, "Album Title to link");
                        if (albumTitle == null) {
                            System.out.println("Operation cancelled.\n");
                            return;
                        }

                        String albumDateStr = Utils.readNonEmptyOrCancel(in, "Album Release Date (YYYY-MM-DD)");
                        if (albumDateStr == null) {
                            System.out.println("Operation cancelled.\n");
                            return;
                        }

                        java.sql.Date albumDate = null;
                        try {
                            albumDate = java.sql.Date.valueOf(albumDateStr);
                        } catch (IllegalArgumentException e) {
                            System.out.println("Invalid date format. Operation cancelled.\n");
                            return;
                        }

                        if (!new AlbumMenu(conn, in).albumExists(albumTitle, albumDate)) {
                            System.out.print("Album '" + albumTitle + "' not found. Do you want to add this album first? (y/n): ");
                            String input = in.nextLine().trim();
                            System.out.println();
                            if (input.equalsIgnoreCase("y")) {
                                new AlbumMenu(conn, in).addAlbum(false); // adds Album without forcing user to enter Album's linking logic
                            } else {
                                System.out.println("Cannot link producer. Operation cancelled.\n");
                                return;
                            }
                        }

                        // Finally link producer to album if not already linked
                        if (!new RelationshipMenu(conn, in).albumHasProducer(albumTitle, albumDate, name)) {
                            new RelationshipMenu(conn, in).linkProducedBy(name, albumTitle, albumDate);
                        }
                        break;
                    } else if (linkAlbum.equalsIgnoreCase("n")) {
                        System.out.println("Chose not to link.");
                        System.out.println();
                        break;
                    } else {System.out.println("Invalid choice. Please try again.");}
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void editProducer() { //UPDATE Producer row by PK (Name)
        String oldName; //Hold current producer name (PK)
        while (true) { //Loop so user can type 'list' and then re-prompt
            String s =  Utils.readLineOrCancel(in,"Enter Producer Name to edit (type 'list' to list all; or 'q' to cancel): "); //Prompt with list/cancel help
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
            Utils.SqlErrorHandler(e); //Friendly diagnostics
            return; //Exit on error
        }

        // Prompt in EditSongs style
        System.out.print("New Name (Current: '" + currentName + "'. Enter SAME value to keep, or 'q' to cancel): "); //Prompt for new value
        String newName = in.nextLine().trim(); //Read input
        if ( Utils.isCancel(newName)) { System.out.println("(Operation cancelled)\n"); return; } //Allow cancel
        if (newName.isEmpty()) { System.out.println("(No input entered. Operation cancelled)\n"); return; } //Require non-empty

        // Review before updating
        Utils.printReview(new String[][]{ //Show summary for confirmation
                {"Old Name", currentName},
                {"New Name", newName}
        });
        if (! Utils.confirmProceed(in,"Update this producer?")) return; //Ask for confirmation

        final String sql = "UPDATE Producer SET Name = ? WHERE Name = ?"; //Update statement
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepare update
            ps.setString(1, newName); //Bind new value
            ps.setString(2, oldName); //Bind old PK
            int rows = ps.executeUpdate(); //Execute update
            System.out.println(rows == 1 ? "Producer updated.\n" : "No matching producer.\n"); //Report result
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            Utils.SqlErrorHandler(e); //Friendly diagnostics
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
            Utils.SqlErrorHandler(e);
        }
    }

    private void searchProducers() {
        String term =  Utils.readLineOrCancel(in,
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
            Utils.SqlErrorHandler(e);
        }
    }

    private void deleteProducer() { //DELETE Producer by PK. Clear prompt + list affordance.
        String name; //PK (single column)
        while (true) { //Loop so user can type 'list' and come back
            System.out.print("Enter Producer Name to delete (type 'list' to list producers; or 'q' to cancel): "); //Explicit delete prompt
            String s = in.nextLine().trim(); //Read raw input (no auto-cancel on empty)
            if (s.equalsIgnoreCase("q") || s.equalsIgnoreCase("quit") || s.equalsIgnoreCase("cancel")
                    || s.equalsIgnoreCase("back") || s.equals("0")) { //Explicit cancel words
                System.out.println("(Operation cancelled)\n");
                return;
            }
            if (s.equalsIgnoreCase("list")) { listProducers(); continue; } //Show current rows, then re-prompt
            if (!s.isBlank()) { name = s; break; } //Got a value
            System.out.println("Value is required. Try again."); //Empty -> reprompt
        }

        System.out.println("WARNING: Deleting may cascade to related rows (ProducedBy)."); //Cascade reminder
        Utils.printReview(new String[][]{ //Display summary for user before committing.
                {"Name", name}
        });
        if (! Utils.confirmProceed(in,"Delete this producer?")) return; //Require user confirmation.

        final String sql = "DELETE FROM Producer WHERE Name = ?"; //SQL statement
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepared statement for delete
            ps.setString(1, name); //Bind Name
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Producer deleted.\n" : "No matching producer (0 rows deleted).\n"); //User feedback print
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            Utils.SqlErrorHandler(e); //User-friendly hints
        }
    }

    public boolean producerExists(String producerName) {
        final String sql = "SELECT 1 FROM Producer WHERE Name = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, producerName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // returns true if producer exists
            }
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
            return false;
        }
    }

}
