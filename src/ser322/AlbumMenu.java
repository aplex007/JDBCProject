package ser322;

import java.sql.*;
import java.util.Scanner;

public class AlbumMenu {
    private final Connection conn;
    private final Scanner in;

    public AlbumMenu(Connection conn, Scanner in) {
        this.conn = conn;
        this.in = in;
    }

    public void show() {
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

    public void addAlbum() { addAlbum(true); }

    public void addAlbum(boolean runLinkWizard) { //INSERT Album row. User prompts for each section and option to quit during entry.
        String title = Utils.readNonEmptyOrCancel(in, "Album Title");
        //Required Title or cancel
        if (title == null) return;

        java.sql.Date releaseDate = Utils.readDateOrCancel(in,"Album ReleaseDate"); //Required ReleaseDate
        if (releaseDate == null) return;

        Utils.printReview(new String[][]{ //Display summary for user before committing
                {"Title", title},
                {"ReleaseDate", releaseDate.toString()}
        });
        if (!Utils.confirmProceed(in, "Insert this album?")) return; //Require user confirmation

        final String sql = "INSERT INTO Album (Title, ReleaseDate) VALUES (?, ?)"; //SQL Insert statement
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepared statement
            ps.setString(1, title); //Bind Title
            ps.setDate(2, releaseDate); //Bind ReleaseDate
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Album inserted.\n" : "No rows inserted.\n"); //User feedback

            //Checks whether to run linking logic
            if (!runLinkWizard) {
                return;
            }

            //Add and/or link Producer
            if (!new RelationshipMenu(conn, in).albumHasProducer(title, releaseDate)) {
                System.out.println("Album does not have a producer.");

                //Loop until valid entry
                while (true) {
                    System.out.print("Do you want to link a producer to this album? (y/n): ");
                    String linkProducer = in.nextLine().trim();
                    System.out.println();
                    if (linkProducer.equalsIgnoreCase("y")) {
                        // Changed: use explicit-quit and re-prompt instead of cancelling the whole method.
                        String producerName = null;
                        while (true) {
                            System.out.print("Producer Name to link (or 'q' to skip): ");
                            String s = in.nextLine().trim();
                            if (Utils.isQuitWord(s)) {
                                producerName = null;
                                break;
                            } //Skip linking producer
                            if (!s.isBlank()) {
                                producerName = s;
                                break;
                            } //Got a value
                            System.out.println("Value is required. Try again.");
                        }
                        if (producerName != null) {
                            if (!new ProducerMenu(conn, in).producerExists(producerName)) {
                                System.out.print("Producer '" + producerName + "' not found. Do you want to add this producer first? (y/n): ");
                                String input = in.nextLine().trim();
                                System.out.println();
                                if (input.equalsIgnoreCase("y")) {
                                    new ProducerMenu(conn, in).addProducer(false); //add Producer without entering Producer's linking logic
                                } else {
                                    System.out.println("Cannot link producer. Skipping producer link.\n"); // Changed: do not return; continue flow
                                }
                            }
                            // Insert into ProducedBy table if not already added
                            if (!new RelationshipMenu(conn, in).albumHasProducer(title, releaseDate, producerName)) {
                                new RelationshipMenu(conn, in).linkProducedBy(producerName, title, releaseDate);
                            }
                        }
                        break;
                    } else if (linkProducer.equalsIgnoreCase("n")) {
                        System.out.println("Chose not to link.");
                        System.out.println();
                        break;
                    } else { System.out.println("Invalid choice. Please try again."); }
                }
            }

            //Add and/or link Artist
            if (!new RelationshipMenu(conn, in).albumHasArtist(title, releaseDate)) {
                System.out.println("Album does not have an artist linked.");

                //Loop until valid entry
                while (true) {
                    System.out.print("Do you want to link an artist to this album? (y/n): ");
                    String linkArtist = in.nextLine().trim();
                    System.out.println();
                    if (linkArtist.equalsIgnoreCase("y")) {
                        // Changed: explicit-quit + re-prompt
                        String artistName = null;
                        while (true) {
                            System.out.print("Artist Name to link (or 'q' to skip): ");
                            String s = in.nextLine().trim();
                            if (Utils.isQuitWord(s)) {
                                artistName = null;
                                break;
                            } //Skip linking artist
                            if (!s.isBlank()) {
                                artistName = s;
                                break;
                            }
                            System.out.println("Value is required. Try again.");
                        }
                        java.sql.Date artistDebut = null;
                        if (artistName != null) {
                            while (true) {
                                System.out.print("Artist Debut Date (YYYY-MM-DD) (or 'q' to skip): ");
                                String s = in.nextLine().trim();
                                if (Utils.isQuitWord(s)) {
                                    artistDebut = null;
                                    break;
                                } //Skip linking artist
                                try {
                                    artistDebut = java.sql.Date.valueOf(s);
                                    break;
                                } catch (IllegalArgumentException iae) {
                                    System.out.println("Invalid date format. Use YYYY-MM-DD.");
                                }
                            }
                        }

                        if (artistName != null && artistDebut != null) {
                            if (!new ArtistMenu(conn, in).artistExists(artistName, artistDebut)) {
                                System.out.print("Artist '" + artistName + "' with debut " + artistDebut + " not found. Do you want to add this artist first? (y/n): ");
                                String input = in.nextLine().trim();
                                System.out.println();
                                if (input.equalsIgnoreCase("y")) {
                                    new ArtistMenu(conn, in).addArtist(false); // add Artist without entering Artist's linking logic
                                } else {
                                    System.out.println("Cannot link artist. Skipping artist link.\n"); // Changed: do not return; continue flow
                                }
                            }
                            // Insert into RecordedBy table if not already linked
                            if (!new RelationshipMenu(conn, in).albumHasArtist(title, releaseDate, artistName, artistDebut)) {
                                new RelationshipMenu(conn, in).linkRecordedBy(artistName, artistDebut, title, releaseDate);
                            }
                        }
                        break;
                    } else if (linkArtist.equalsIgnoreCase("n")) {
                        System.out.println("Chose not to link.");
                        System.out.println();
                        break;
                    } else { System.out.println("Invalid choice. Please try again."); }
                }
            }

            // Add and/or link Song
            if (!new RelationshipMenu(conn, in).albumHasSong(title, releaseDate)) {
                System.out.println("Album does not have any songs.");

                //Loop until valid entry
                while (true) {
                    System.out.print("Do you want to link a song to this album? (y/n): ");
                    String linkSong = in.nextLine().trim();
                    System.out.println();

                    if (linkSong.equalsIgnoreCase("y")) {
                        // Changed: explicit-quit + re-prompt for title
                        String songTitle = null;
                        while (true) {
                            System.out.print("Song Title to link (or 'q' to skip): ");
                            String s = in.nextLine().trim();
                            if (Utils.isQuitWord(s)) {
                                songTitle = null;
                                break;
                            } //Skip linking song
                            if (!s.isBlank()) {
                                songTitle = s;
                                break;
                            }
                            System.out.println("Value is required. Try again.");
                        }

                        // Changed: explicit-quit + re-prompt for date
                        java.sql.Date songDate = null;
                        if (songTitle != null) {
                            while (true) {
                                System.out.print("Song Release Date (YYYY-MM-DD) (or 'q' to skip): ");
                                String s = in.nextLine().trim();
                                if (Utils.isQuitWord(s)) {
                                    songDate = null;
                                    break;
                                } //Skip linking song
                                try {
                                    songDate = java.sql.Date.valueOf(s);
                                    break;
                                } catch (IllegalArgumentException e) {
                                    System.out.println("Invalid date format. Use YYYY-MM-DD.");
                                }
                            }
                        }

                        if (songTitle != null && songDate != null) {
                            if (!new SongMenu(conn, in).songExists(songTitle, songDate)) {
                                System.out.print("Song '" + songTitle + "' not found. Do you want to add this song first? (y/n): ");
                                String input = in.nextLine().trim();
                                System.out.println();
                                if (input.equalsIgnoreCase("y")) {
                                    new SongMenu(conn, in).addSong(false); // add Song without entering Song's linking logic
                                } else {
                                    System.out.println("Cannot link song. Skipping song link.\n"); // Changed: do not return; continue flow
                                }
                            }

                            // Insert into Has relationship table if not already linked
                            if (!new RelationshipMenu(conn, in).albumHasSong(title, releaseDate, songTitle, songDate)) {
                                int trackNumber;
                                System.out.println();
                                while (true) {
                                    System.out.print("Enter track number: ");
                                    String trackInput = in.nextLine().trim();
                                    try {
                                        trackNumber = Integer.parseInt(trackInput);
                                        break;
                                    } catch (NumberFormatException e) {
                                        System.out.println("Invalid number. Please enter an integer.\n");
                                    }
                                }
                                new RelationshipMenu(conn, in).linkHas(songTitle, songDate, title, releaseDate, trackNumber);
                            }
                        }
                        break;
                    } else if (linkSong.equalsIgnoreCase("n")) {
                        System.out.println("Chose not to link.");
                        System.out.println();
                        break;
                    } else {
                        System.out.println("Invalid choice. Please try again.");
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e); //User Friendly hints
        }

    }

    private void editAlbum() { //UPDATE Album by PK (Title + ReleaseDate)
        // Prompt user for existing Album PK

        String oldTitle; //Required
        while (true) { // loop so user can type 'list' and come back
            String s = Utils.readLineOrCancel(in,"Enter Album Title to edit (type 'list' to list all; or 'q' to cancel): "); // updated prompt + list affordance
            if (s == null) return; // User cancelled
            if (s.equalsIgnoreCase("list")) { listAlbums(); continue; } // Show current rows, then re-prompt
            if (!s.isBlank()) { oldTitle = s.trim(); break; } // got a value
            System.out.println("Value is required. Try again."); // empty -> reprompt
        }

        java.sql.Date oldRelease; // Required
        while (true) { // same pattern for release date
            String s = Utils.readLineOrCancel(in,"Enter ReleaseDate YYYY-MM-DD (type 'list' to list all; or 'q' to cancel): "); // updated prompt + list affordance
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
            Utils.SqlErrorHandler(e);
            return;
        }

        // Prompt user for new values
        System.out.print("New Title (Enter SAME value to keep '" + currTitle + "', or 'q' to cancel): ");
        String s1 = in.nextLine();
        if (Utils.isCancel(s1)) { System.out.println("(Operation cancelled)\n"); return; }
        String newTitle = s1.trim().isEmpty() ? currTitle : s1.trim();

        System.out.print("New ReleaseDate YYYY-MM-DD (Enter SAME value to keep " + currRelease + ", or 'q' to cancel): ");
        String s2 = in.nextLine();
        if (Utils.isCancel(s2)) { System.out.println("(Operation cancelled)\n"); return; }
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
        Utils.printReview(new String[][]{
                {"Old Title", oldTitle},
                {"Old ReleaseDate", oldRelease.toString()},
                {"New Title", newTitle},
                {"New ReleaseDate", newRelease.toString()}
        });
        if (!Utils.confirmProceed(in,"Apply this update?")) return;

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
            Utils.SqlErrorHandler(e);
        }
    }


    public void listAlbums() { // SELECT all albums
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
            Utils.SqlErrorHandler(e);
        }
    }

    private void searchAlbums() { // Search albums by Title or ReleaseDate
        String term = Utils.readLineOrCancel(in,"Album Title contains OR ReleaseDate YYYY-MM-DD (type 'list' to list all; 'q' to cancel): ");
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
            Utils.SqlErrorHandler(e);
        }
    }

    private void deleteAlbum() { //DELETE Album by composite PK. Clear prompts + list affordance.
        String title; //PK part 1
        while (true) { //Loop so user can type 'list' and come back
            System.out.print("Enter Album Title to delete (type 'list' to list albums; or 'q' to cancel): "); //Explicit delete prompt
            String s = in.nextLine(); //Read raw input (do not auto-cancel on blank)
            String t = (s == null) ? "" : s.trim(); //Normalize
            // Explicit cancel only (blank is NOT cancel)
            if (t.equalsIgnoreCase("q") || t.equalsIgnoreCase("quit") || t.equalsIgnoreCase("cancel")
                    || t.equalsIgnoreCase("back") || t.equals("0")) { System.out.println("(Operation cancelled)\n"); return; } //Cancel.
            if (t.equalsIgnoreCase("list")) { listAlbums(); continue; } //Show current rows, then re-prompt
            if (!t.isEmpty()) { title = t; break; } //Got a value
            System.out.println("Value is required. Try again."); //Empty -> reprompt
        }

        java.sql.Date release; //PK part 2
        while (true) { //Same pattern for date
            System.out.print("Enter ReleaseDate YYYY-MM-DD (type 'list' to list albums; or 'q' to cancel): "); //Explicit delete prompt
            String s = in.nextLine(); //Read raw input (do not auto-cancel on blank)
            String t = (s == null) ? "" : s.trim(); //Normalize
            // Explicit cancel only (blank is NOT cancel)
            if (t.equalsIgnoreCase("q") || t.equalsIgnoreCase("quit") || t.equalsIgnoreCase("cancel")
                    || t.equalsIgnoreCase("back") || t.equals("0")) { System.out.println("(Operation cancelled)\n"); return; } //Cancel.
            if (t.equalsIgnoreCase("list")) { listAlbums(); continue; } //Show table, then re-prompt
            try { release = java.sql.Date.valueOf(t); break; } //Strict parse
            catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); } //Bad date -> reprompt
        }

        System.out.println("WARNING: Deleting may cascade to related rows (ProducedBy/RecordedBy/Has)."); //Cascade reminder
        Utils.printReview(new String[][]{ //Display summary for user before committing.
                {"Title", title},
                {"ReleaseDate", release.toString()}
        });
        if (!Utils.confirmProceed(in,"Delete this album?")) return; //Require user confirmation.

        final String sql = "DELETE FROM Album WHERE Title=? AND ReleaseDate=?"; //SQL statement using composite PK
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepared statement for delete
            ps.setString(1, title); //Bind Title
            ps.setDate(2, release); //Bind ReleaseDate
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Album deleted.\n" : "No matching album (0 rows deleted).\n"); //User feedback print
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            Utils.SqlErrorHandler(e); //User-friendly hints
        }
    }

    public boolean albumExists(String albumTitle, java.sql.Date releaseDate) {
        final String sql = "SELECT 1 FROM Album WHERE Title = ? AND ReleaseDate = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, albumTitle);
            ps.setDate(2, releaseDate);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true if album exists
            }
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
            return false;
        }
    }
}
