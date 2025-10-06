package ser322;

import java.sql.*;
import java.util.Scanner;

public class GenreMenu {
    private final Connection conn;
    private final Scanner in;

    public GenreMenu(Connection conn, Scanner in) {
        this.conn = conn;
        this.in = in;
    }

    public void show() {
        while (true) {
            System.out.println("-- Genres --");
            System.out.println("1) Add genre");
            System.out.println("2) Edit genre");
            System.out.println("3) List genres");
            System.out.println("4) Search genres");
            System.out.println("5) Delete genre");
            System.out.println("0) Back");
            System.out.print("Choose: ");

            String c = in.nextLine().trim();
            System.out.println();

            switch (c) {
                case "1" -> addGenre();
                case "2" -> editGenre();
                case "3" -> listGenres();
                case "4" -> searchGenres();
                case "5" -> deleteGenre();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    public void addGenre() { addGenre(true); }

    public void addGenre(boolean runLinkWizard) {
        String name = Utils.readNonEmptyOrCancel(in, "Genre Name");
        if (name == null) return;

        final String sql = "INSERT INTO Genre (Name) VALUES (?)"; //SQL Insert
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name); //Bind name
            int rows = ps.executeUpdate(); //Execute
            System.out.println(rows == 1 ? "Genre inserted.\n" : "No rows inserted.\n"); //User feedback

            if (!runLinkWizard) {
                return;
            }
            //Link to Has relation

            if (!new RelationshipMenu(conn, in).genreHasSong(name)) {
                System.out.println("Genre does not have any songs linked.");

                //Loop until valid entry
                while (true) {
                    System.out.print("Do you want to link a song to this genre? (y/n): ");
                    String linkSong = in.nextLine().trim();
                    System.out.println();

                    if (linkSong.equalsIgnoreCase("y")) {
                        String songTitle = Utils.readNonEmptyOrCancel(in, "Song Title to link");
                        if (songTitle == null) {
                            System.out.println("Operation cancelled.\n");
                            return;
                        }

                        String songDateStr = Utils.readNonEmptyOrCancel(in, "Song Release Date (YYYY-MM-DD)");
                        if (songDateStr == null) {
                            System.out.println("Operation cancelled.\n");
                            return;
                        }

                        java.sql.Date songDate;
                        try {
                            songDate = java.sql.Date.valueOf(songDateStr);
                        } catch (IllegalArgumentException e) {
                            System.out.println("Invalid date format. Operation cancelled.\n");
                            return;
                        }

                        // Ensure the song exists
                        if (!new SongMenu(conn, in).songExists(songTitle, songDate)) {
                            System.out.print("Song '" + songTitle + "' not found. Do you want to add this song first? (y/n): ");
                            String input = in.nextLine().trim();
                            System.out.println();
                            if (input.equalsIgnoreCase("y")) {
                                new SongMenu(conn, in).addSong(false); // add Song without entering Song's linking logic
                            } else {
                                System.out.println("Cannot link genre. Operation cancelled.\n");
                                return;
                            }
                        }

                        // After ensuring existence, avoid duplicate linking
                        if (!new RelationshipMenu(conn, in).genreHasSong(name, songTitle, songDate)) {
                            new RelationshipMenu(conn, in).linkBelongsTo(songTitle, songDate, name);
                        }
                        break;
                    } else if (linkSong.equalsIgnoreCase("n")) {
                        System.out.println("Chose not to link.");
                        System.out.println();
                        break;
                    } else { System.out.println("Invalid choice. Please try again."); }
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            Utils.SqlErrorHandler(e); //Friendly SQL error hints
        }
    }

    private void editGenre() {
        //Update Genre row by PK (Name)
        String oldName = null;
        while (true) {
            oldName = Utils.readNonEmptyOrCancel(in, "Enter Genre Name to edit (type 'list' to list all; or 'q' to cancel): "); //Prompt old name
            if (oldName == null) return;
            if (oldName.equalsIgnoreCase("list")) { listGenres(); continue; } //Show all genres then re-prompt
            if (!oldName.isBlank()) { break; } //Got a non-empty name -> proceed
            System.out.println("Value is required. Try again."); //Empty input -> re-prompt
        }

        final String checkSql = "SELECT Name FROM Genre WHERE Name = ?"; //SQL to verify row exists
        String currentName = null;
        try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
            ps.setString(1, oldName); //Bind PK
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) { //No match found
                    System.out.println("Genre not found.\n");
                    return;
                }
                currentName = rs.getString("Name"); //Read current name
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + checkSql);
            Utils.SqlErrorHandler(e);
            return;
        }

        System.out.print("New Name (Current: '" + currentName + "'. Enter SAME value to keep, or 'q' to cancel): "); //Prompt new value
        String newName = in.nextLine().trim();
        if (Utils.isCancel(newName)) {
            System.out.println("(Operation cancelled)\n");
            return;
        }
        if (newName.isEmpty()) {
            System.out.println("(No input entered. Cancelled)\n");
            return;
        }

        Utils.printReview(new String[][]{ //Display summary for confirmation
                {"Old Name", currentName},
                {"New Name", newName}
        });
        if (!Utils.confirmProceed(in, "Update this genre?")) return; //Ask for confirmation

        final String upd = "UPDATE Genre SET Name = ? WHERE Name = ?"; //SQL Update statement
        try (PreparedStatement ps = conn.prepareStatement(upd)) {
            ps.setString(1, newName); //Bind new value
            ps.setString(2, oldName); //Bind old value
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Genre updated.\n" : "No matching genre.\n"); //User feedback
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + upd);
            Utils.SqlErrorHandler(e);
        }

    }

    public void listGenres() {
        final String sql = "SELECT Name FROM Genre ORDER BY Name"; //SQL select
        final int w1 = 30; //Column width

        System.out.printf("%-" + w1 + "s%n", "Name"); //Header
        System.out.println("-".repeat(w1)); //Rule line

        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean any = false;
            while (rs.next()) { //Iterate rows
                any = true;
                String name = rs.getString("Name");
                System.out.printf("%-" + w1 + "s%n", name == null ? "" : name);
            }
            if (!any) System.out.println("(no rows)"); //No data
            System.out.println();

        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void searchGenres() {
        String term = Utils.readLineOrCancel(in,
                "Genre Name contains (type 'list' to list all; 'q' to cancel): ");
        if (term == null) return;
        term = term.trim();

        if (term.equalsIgnoreCase("list")) {
            listGenres();
            return;
        }
        if (term.isEmpty()) {
            System.out.println("(Nothing entered. Type 'list' to show all.)\n");
            return;
        }

        final String sql = "SELECT Name FROM Genre WHERE Name LIKE ? ORDER BY Name";
        System.out.printf("%-25s%n", "Name");
        System.out.println("-".repeat(25));

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            String like = "%" + term + "%";
            ps.setString(1, like);
            try (ResultSet rs = ps.executeQuery()) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    System.out.printf("%-25s%n", rs.getString("Name"));
                }
                if (!any) System.out.println("(no rows)");
                System.out.println();
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void deleteGenre() {
        // Let user view existing genres first
        System.out.print("Type 'list' to view genres first, or press Enter to continue (or 'q' to cancel): ");
        String s = in.nextLine().trim();
        if (s.equalsIgnoreCase("q") || s.equalsIgnoreCase("quit")
                || s.equalsIgnoreCase("cancel") || s.equalsIgnoreCase("back") || s.equals("0")) {
            System.out.println("(Operation cancelled)\n");
            return;
        }
        if (s.equalsIgnoreCase("list")) {
            listGenres();
        }

        // Ask for genre name
        String name = Utils.readNonEmptyOrCancel(in, "Genre Name (to delete)");
        if (name == null) return;

        System.out.println("WARNING: Deleting may cascade to related rows (BelongsTo)."); // Cascade reminder
        Utils.printReview(new String[][]{
                {"Name", name}
        });
        if (!Utils.confirmProceed(in, "Delete this genre?")) return; // Require confirmation

        final String sql = "DELETE FROM Genre WHERE Name = ?"; // SQL statement
        try (PreparedStatement ps = conn.prepareStatement(sql)) { // Prepared statement for delete
            ps.setString(1, name); // Bind name
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Genre deleted.\n" : "No matching genre (0 rows deleted).\n"); // Feedback
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }
}
