package ser322;

import java.sql.*;
import java.util.Scanner;

public class SongMenu {
    private final Connection conn;
    private final Scanner in;

    public SongMenu(Connection conn, Scanner in) {
        this.conn = conn;
        this.in = in;
    }

    public void show() {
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
    public void addSong() { addSong(true); }

    public void addSong(boolean runLinkWizard) { //INSERT Song row. Primary composite key: Title + ReleaseDate. Optional: SongWriter, Duration.
        String title = Utils.readNonEmptyOrCancel(in, "Song Title"); //Primary key part 1
        if (title == null) return;

        java.sql.Date release = Utils.readDateOrCancel(in, "Song ReleaseDate"); //Primary key part 2
        if (release == null) return;

        System.out.print("Songwriter (optional; Enter = NULL; or 'q' to cancel): "); //Optional songwriter
        String swInput = in.nextLine(); //Raw input
        if (Utils.isQuitWord(swInput)) { System.out.println("(Operation cancelled)\n"); return; } //Allow cancel only on explicit quit words
        String songWriter = swInput.trim().isEmpty() || swInput.equalsIgnoreCase("null") ? null : swInput.trim(); //Normalize

        System.out.print("Duration (optional; format HH:MM:SS; Enter = NULL; or 'q' to cancel): "); //Optional duration
        String durInput = in.nextLine(); //Raw input
        if (Utils.isQuitWord(durInput)) { System.out.println("(Operation cancelled)\n"); return; } //Allow cancel only on explicit quit words
        java.sql.Time duration = null; //Nullable
        if (!durInput.trim().isEmpty() && !durInput.equalsIgnoreCase("null")) { //Only parse if non-empty and not "null"
            try { duration = java.sql.Time.valueOf(durInput.trim()); } //Parse to HH:MM:SS
            catch (IllegalArgumentException e) { System.out.println("Invalid time format. Use HH:MM:SS.\n"); return; } //Bad time -> abort
        }

        Utils.printReview(new String[][]{ //Display summary for user before committing.
                {"Title", title},
                {"ReleaseDate", release.toString()},
                {"Songwriter", songWriter == null ? "" : songWriter},
                {"Duration", duration == null ? "" : duration.toString()}
        });
        if (!Utils.confirmProceed(in, "Insert this song?")) return; //Require confirmation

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
            Utils.SqlErrorHandler(e); //Hints
            return; //Stop wizard on song insert failure
        }

        if (!runLinkWizard) {
            return;
        }

        // --- Link to Artist (PerformedBy) ---
        while (true) { //Loop until valid entry
            System.out.print("Link this song to an Artist now? [y/N]: "); //Offer link step
            String linkArtistAns = in.nextLine().trim(); //Read answer
            if (linkArtistAns.equalsIgnoreCase("y") || linkArtistAns.equalsIgnoreCase("yes")) { //If yes…
                String aStage = null; //StageName holder
                while (true) { //StageName prompt with list affordance
                    System.out.print("Artist StageName (type 'list' to list artists; or 'q' to skip): "); //Plain prompt
                    String s = in.nextLine().trim(); //Raw input
                    if (s.equalsIgnoreCase("q")) { aStage = null; break; } //Skip link
                    if (s.equalsIgnoreCase("list")) { new ArtistMenu(conn, in).listArtists(); continue; } //Show list then re-prompt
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
                        final String chkArtist = "SELECT 1 FROM Artist WHERE StageName=? AND DebutDate=?"; //Existence check
                        boolean artistExists = false; //Flag
                        try (PreparedStatement check = conn.prepareStatement(chkArtist)) { //Prepared check
                            check.setString(1, aStage); //Bind StageName
                            check.setDate(2, aDebut);   //Bind DebutDate
                            try (ResultSet rs = check.executeQuery()) { artistExists = rs.next(); } //Exists if any row
                        } catch (SQLException e) {
                            System.err.println("SQL attempted: " + chkArtist); //Show attempted SQL
                            Utils.SqlErrorHandler(e); //Hints
                        }

                        if (!artistExists) { //No artist -> offer to add inline
                            System.out.print("Artist not found. Add it now? [y/N]: "); //Inline add prompt
                            String addNow = in.nextLine().trim(); //Read answer
                            if (addNow.equalsIgnoreCase("y") || addNow.equalsIgnoreCase("yes")) {
                                new ArtistMenu(conn, in).addArtist(false); //Let user add artist (RealName optional) WITHOUT linking wizard
                                // Re-check existence after add
                                try (PreparedStatement check = conn.prepareStatement(chkArtist)) {
                                    check.setString(1, aStage);
                                    check.setDate(2, aDebut);
                                    try (ResultSet rs = check.executeQuery()) { artistExists = rs.next(); }
                                } catch (SQLException e) {
                                    System.err.println("SQL attempted: " + chkArtist);
                                    Utils.SqlErrorHandler(e);
                                }
                            } else {
                                System.out.println("Add it first (Artists -> Add artist), then link later via Songs.\n"); //Guidance
                            }
                        }

                        if (artistExists && !new RelationshipMenu(conn, in).artistHasSong(title, release, aStage, aDebut)) { //Create link if artist exists and no link established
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
                                Utils.SqlErrorHandler(e); //Hints
                            }
                        }
                    }
                }
                break;
            } else if (linkArtistAns.equalsIgnoreCase("n")) {
                System.out.println("Chose not to link.\n"); //Skip
                break;
            } else {
                System.out.println("Invalid entry. Please try again\n"); //Retry
            }
        }

        // --- Add to Album (Has) ---
        while (true) { //Loop until valid entry
            System.out.print("Add this song to an Album (track) now? [y/N]: "); //Offer track link
            String linkAlbumAns = in.nextLine().trim(); //Read answer
            if (linkAlbumAns.equalsIgnoreCase("y") || linkAlbumAns.equalsIgnoreCase("yes")) { //If yes…
                String alTitle = null; //Album title
                while (true) { //Loop to allow 'list'
                    System.out.print("Album Title (type 'list' to list albums; or 'q' to skip): "); //Plain prompt
                    String s = in.nextLine().trim(); //Raw input
                    if (s.equalsIgnoreCase("q")) { alTitle = null; break; } //Skip
                    if (s.equalsIgnoreCase("list")) { new AlbumMenu(conn, in).listAlbums(); continue; } //List then re-prompt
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
                        String s = Utils.readLineOrCancel(in, "TrackNumber (positive integer; or 'q' to skip): "); //Use helper to allow cancel/skip
                        if (s == null) { track = null; break; } //Skip
                        try {
                            int t = Integer.parseInt(s.trim()); //Parse int
                            if (t <= 0) { System.out.println("TrackNumber must be positive."); continue; } //Validate positive
                            track = t; break; //OK
                        } catch (NumberFormatException nfe) { System.out.println("Invalid integer. Try again."); } //Bad int
                    }

                    if (alRelease != null && track != null) { //Have all album link parts
                        final String chkAlbum = "SELECT 1 FROM Album WHERE Title=? AND ReleaseDate=?"; //Existence check
                        boolean albumExists = false; //Flag
                        try (PreparedStatement check = conn.prepareStatement(chkAlbum)) { //Prepared check
                            check.setString(1, alTitle);  //Bind Title
                            check.setDate(2, alRelease);  //Bind ReleaseDate
                            try (ResultSet rs = check.executeQuery()) { albumExists = rs.next(); } //Exists?
                        } catch (SQLException e) {
                            System.err.println("SQL attempted: " + chkAlbum); //Show attempted SQL
                            Utils.SqlErrorHandler(e); //Hints
                        }

                        if (!albumExists) { //No album -> offer to add inline
                            System.out.print("Album not found. Add it now? [y/N]: "); //Inline add prompt
                            String addNow = in.nextLine().trim();
                            if (addNow.equalsIgnoreCase("y") || addNow.equalsIgnoreCase("yes")) {
                                new AlbumMenu(conn, in).addAlbum(false); //Add album without entering Album's linking logic
                                // Re-check existence after add
                                try (PreparedStatement check = conn.prepareStatement(chkAlbum)) {
                                    check.setString(1, alTitle);
                                    check.setDate(2, alRelease);
                                    try (ResultSet rs = check.executeQuery()) { albumExists = rs.next(); }
                                } catch (SQLException e) {
                                    System.err.println("SQL attempted: " + chkAlbum);
                                    Utils.SqlErrorHandler(e);
                                }
                            } else {
                                System.out.println("Add it first (Albums -> Add album), then link later via Songs.\n"); //Guidance
                            }
                        }

                        if (albumExists && !new RelationshipMenu(conn, in).albumHasSong(alTitle, alRelease, title, release)) { //Create link if album exists and link not already established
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
                                Utils.SqlErrorHandler(e); //Hints
                            }
                        }
                    }
                }
                break;
            } else if (linkAlbumAns.equalsIgnoreCase("n")) {
                System.out.println("Chose not to link.\n"); //Skip
                break;
            } else {
                System.out.println("Invalid entry. Please try again\n"); //Retry
            }
        }

        // --- Tag with Genre (BelongsTo) ---
        while (true) { //Loop until valid entry
            System.out.print("Tag this song with a Genre now? [y/N]: "); //Offer tag step
            String tagAns = in.nextLine().trim(); //Read answer
            if (tagAns.equalsIgnoreCase("y") || tagAns.equalsIgnoreCase("yes")) { //If yes…
                System.out.print("Genre Name (or 'q' to skip): "); //Plain prompt (no list dependency)
                String g = in.nextLine().trim(); //Raw input
                if (!g.equalsIgnoreCase("q") && !g.isBlank()) { //Proceed if not skipped
                    final String chkGenre = "SELECT 1 FROM Genre WHERE Name=?"; //Existence check
                    boolean genreExists = false; //Flag
                    try (PreparedStatement check = conn.prepareStatement(chkGenre)) { //Prepared check
                        check.setString(1, g); //Bind Name
                        try (ResultSet rs = check.executeQuery()) { genreExists = rs.next(); } //Exists?
                    } catch (SQLException e) {
                        System.err.println("SQL attempted: " + chkGenre); //Show attempted SQL
                        Utils.SqlErrorHandler(e); //Hints
                    }

                    if (!genreExists) { //No genre -> offer to add inline
                        System.out.print("Genre not found. Add it now? [y/N]: "); //Inline add prompt
                        String addNow = in.nextLine().trim();
                        if (addNow.equalsIgnoreCase("y") || addNow.equalsIgnoreCase("yes")) {
                            new GenreMenu(conn, in).addGenre(false); //Add genre without entering Genre's linking logic
                            // Re-check existence after add
                            try (PreparedStatement check = conn.prepareStatement(chkGenre)) {
                                check.setString(1, g);
                                try (ResultSet rs = check.executeQuery()) { genreExists = rs.next(); }
                            } catch (SQLException e) {
                                System.err.println("SQL attempted: " + chkGenre);
                                Utils.SqlErrorHandler(e);
                            }
                        } else {
                            System.out.println("Add it first (Genres -> Add genre), then tag later via Songs.\n"); //Guidance
                        }
                    }

                    if (genreExists && !new RelationshipMenu(conn, in).genreHasSong(g, title, release)) { //Create link if genre exists and no link already established
                        final String insBelongs = "INSERT INTO BelongsTo (SongTitle, SongDate, GenreName) VALUES (?, ?, ?)"; //Tag SQL
                        try (PreparedStatement ps = conn.prepareStatement(insBelongs)) { //Prepared statement
                            ps.setString(1, title);   //Bind SongTitle
                            ps.setDate(2, release);   //Bind SongDate
                            ps.setString(3, g);       //Bind GenreName
                            ps.executeUpdate(); //Execute tag
                            System.out.println("Tagged with genre.\n"); //Feedback
                        } catch (SQLException e) {
                            System.err.println("SQL attempted: " + insBelongs); //Show attempted SQL
                            Utils.SqlErrorHandler(e); //Hints
                        }
                    }
                }
                break;
            } else if (tagAns.equalsIgnoreCase("n")) {
                System.out.println("Chose not to link.\n"); //Skip
                break;
            } else {
                System.out.println("Invalid entry. Please try again\n"); //Retry
            }
        }
    }

    private void editSong() { //UPDATE Song row by composite PK
        String oldTitle; //PK part 1
        while (true) { //Loop so user can type 'list' and then re-prompt
            String s = Utils.readLineOrCancel(in, "Enter Song Title to edit (type 'list' to list all; or 'q' to cancel): "); //Prompt with list/cancel help
            if (s == null) return; //User cancelled
            if (s.equalsIgnoreCase("list")) { listSongs(); continue; } //Show all songs then re-prompt
            if (!s.isBlank()) { oldTitle = s.trim(); break; } //Got a non-empty title
            System.out.println("Value is required. Try again."); //Empty input -> re-prompt
        }

        java.sql.Date oldRelease; //PK part 2
        while (true) { //Loop so user can type 'list' and then re-prompt
            String s = Utils.readLineOrCancel(in,"Enter ReleaseDate YYYY-MM-DD (type 'list' to list all; or 'q' to cancel): "); //Prompt with list/cancel help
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
            Utils.SqlErrorHandler(e); //Friendly diagnostics
            return; //Exit on error
        }

        // Title
        System.out.print("New Song Title (Current: '" + oldTitle + "'. Enter SAME value to keep, or 'q' to cancel): "); //Prompt next title
        String s1 = in.nextLine().trim(); //Read input
        if (Utils.isCancel(s1)) { System.out.println("(Operation cancelled)\n"); return; } //Allow cancel
        if (s1.isEmpty()) { System.out.println("You must enter a value (cannot be empty).\n"); return; } //Require non-empty
        String newTitle = s1; //Assign new title (can be same as old)

        // Release Date
        System.out.print("New ReleaseDate YYYY-MM-DD (Current: " + oldRelease + ". Enter SAME value to keep, or 'q' to cancel): "); //Prompt date
        String s2 = in.nextLine().trim(); //Read input
        if (Utils.isCancel(s2)) { System.out.println("(Operation cancelled)\n"); return; } //Allow cancel
        java.sql.Date newRelease; //Holder for new date
        try { newRelease = java.sql.Date.valueOf(s2); } //Strict parse
        catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD.\n"); return; } //Bad date -> abort

        // Songwriter
        String writerPrompt = (currWriter == null ? "NULL" : "'" + currWriter + "'"); //Build display of current value
        System.out.print("New Songwriter (Current: " + writerPrompt + ". Enter SAME value to keep, 'NULL' to keep/set NULL, or 'q' to cancel): "); //Prompt writer
        String s3 = in.nextLine().trim(); //Read input
        if (Utils.isCancel(s3)) { System.out.println("(Operation cancelled)\n"); return; } //Allow cancel
        String newWriter = s3.equalsIgnoreCase("NULL") ? null : s3; //Allow explicit NULL

        // Duration
        String durationPrompt = (currDuration == null ? "NULL" : currDuration.toString()); //Build display of current duration
        System.out.print("New Duration HH:MM:SS (Current: " + durationPrompt + ". Enter SAME value to keep, 'NULL' to keep/set NULL, or 'q' to cancel): "); //Prompt duration
        String s4 = in.nextLine().trim(); //Read input
        if (Utils.isCancel(s4)) { System.out.println("(Operation cancelled)\n"); return; } //Allow cancel
        java.sql.Time newDuration; //Holder for new duration
        if (s4.equalsIgnoreCase("NULL")) { newDuration = null; } //Allow explicit NULL
        else {
            try { newDuration = java.sql.Time.valueOf(s4); } //Strict HH:MM:SS parse
            catch (IllegalArgumentException iae) { System.out.println("Invalid time format. Use HH:MM:SS.\n"); return; } //Bad time -> abort
        }

        Utils.printReview(new String[][]{ //Display summary for confirmation
                {"Old Title", oldTitle},
                {"Old ReleaseDate", oldRelease.toString()},
                {"Old Songwriter", currWriter == null ? "" : currWriter},
                {"Old Duration", currDuration == null ? "" : currDuration.toString()},
                {"New Title", newTitle},
                {"New ReleaseDate", newRelease.toString()},
                {"New Songwriter", newWriter == null ? "" : newWriter},
                {"New Duration", newDuration == null ? "" : newDuration.toString()}
        });

        if (!Utils.confirmProceed(in, "Apply this update?")) return; //Require user confirmation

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
            Utils.SqlErrorHandler(e); //Friendly diagnostics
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
            Utils.SqlErrorHandler(e);
        }
    }

    private void searchSongs() { // Search songs by Title, ReleaseDate, or both
        String term = Utils.readLineOrCancel(in,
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
            Utils.SqlErrorHandler(e);
        }
    }

    private void deleteSong() { //DELETE Song by composite PK. Clear prompts + list affordance.
        // Ask for Title with option to list or cancel
        String title; //PK part 1
        while (true) { //Loop so user can type 'list' and come back
            System.out.print("Enter Song Title to delete (type 'list' to list songs; or 'q' to cancel): "); //Explicit delete prompt
            String s = in.nextLine(); //Read raw input
            if (s == null) return; //User quit.
            s = s.trim(); //Normalize
            if (s.equalsIgnoreCase("q") || s.equalsIgnoreCase("quit")
                    || s.equalsIgnoreCase("cancel") || s.equals("0")
                    || s.equalsIgnoreCase("back")) { System.out.println("(Operation cancelled)\n"); return; } //Explicit cancel only
            if (s.equalsIgnoreCase("list")) { listSongs(); continue; } //Show current rows, then re-prompt
            if (!s.isBlank()) { title = s; break; } //Got a value
            System.out.println("Value is required. Try again."); //Empty -> reprompt
        }

        // Ask for ReleaseDate with option to list or cancel
        java.sql.Date release; //PK part 2
        while (true) { //Same pattern for date
            System.out.print("Enter ReleaseDate YYYY-MM-DD (type 'list' to list songs; or 'q' to cancel): "); //Explicit delete prompt
            String s = in.nextLine(); //Read raw input
            if (s == null) return; //User quit.
            s = s.trim(); //Normalize
            if (s.equalsIgnoreCase("q") || s.equalsIgnoreCase("quit")
                    || s.equalsIgnoreCase("cancel") || s.equals("0")
                    || s.equalsIgnoreCase("back")) { System.out.println("(Operation cancelled)\n"); return; } //Explicit cancel only
            if (s.equalsIgnoreCase("list")) { listSongs(); continue; } //Show table, then re-prompt
            try { release = java.sql.Date.valueOf(s); break; } //Strict parse
            catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); } //Bad date -> reprompt
        }

        // Warn about cascades and confirm
        System.out.println("WARNING: Deleting may cascade to related rows (PerformedBy/Has/BelongsTo)."); //Cascade reminder
        Utils.printReview(new String[][]{ //Display summary for user before committing.
                {"Title", title},
                {"ReleaseDate", release.toString()}
        });
        if (!Utils.confirmProceed(in,"Delete this song?")) return; //Require user confirmation.

        // Execute DELETE
        final String sql = "DELETE FROM Song WHERE Title = ? AND ReleaseDate = ?"; //SQL statement using composite PK
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepared statement for delete
            ps.setString(1, title); //Bind Title
            ps.setDate(2, release); //Bind ReleaseDate
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Song deleted.\n" : "No matching song (0 rows deleted).\n"); //User feedback print
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            Utils.SqlErrorHandler(e); //User-friendly hints
        }
    }

    public boolean songExists(String songTitle, java.sql.Date songDate) {
        final String sql = "SELECT 1 FROM Song WHERE Title = ? AND ReleaseDate = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, songTitle);
            ps.setDate(2, songDate);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true if song exists
            }
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
            return false;
        }
    }

}