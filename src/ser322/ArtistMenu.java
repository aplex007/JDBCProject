package ser322;

import java.sql.*;
import java.util.Scanner;

public class ArtistMenu {
    private final Connection conn;
    private final Scanner in;

    public ArtistMenu(Connection conn, Scanner in) {
        this.conn = conn;
        this.in = in;
    }

    public void show() {
        while (true) {
            System.out.println("-- Artists --");
            System.out.println("1) Add artist");
            System.out.println("2) Edit artist");
            System.out.println("3) List artists");
            System.out.println("4) Search artists");
            System.out.println("5) Delete artist");
            System.out.println("0) Back");
            System.out.print("Choose: ");
            String c = in.nextLine().trim();
            System.out.println();
            switch (c) {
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

    //CRUD + Search

    public void addArtist() {
        addArtist(true);
    }

    public void addArtist(boolean runLinkWizard) {
        String stage = Utils.readNonEmptyOrCancel(in, "Artist StageName");
        if (stage == null) return;

        java.sql.Date debut = Utils.readDateOrCancel(in, "Artist DebutDate");
        if (debut == null) return;

        System.out.print("Artist RealName (optional; Enter = NULL; or 'q' to cancel): ");
        String rn = in.nextLine();
        if (Utils.isQuitWord(rn)) { System.out.println("(Operation cancelled)\n"); return; } //Only quit words cancel
        String realName = rn.trim().isEmpty() || rn.equalsIgnoreCase("null") ? null : rn.trim(); //Normalize to NULL

        Utils.printReview(new String[][]{
                {"StageName", stage},
                {"DebutDate", debut.toString()},
                {"RealName", (realName == null ? "" : realName)}
        });
        if (!Utils.confirmProceed(in, "Insert this artist?")) return;

        final String sql = "INSERT INTO Artist (StageName, DebutDate, RealName) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, stage);
            ps.setDate(2, debut);
            if (realName == null) ps.setNull(3, Types.VARCHAR); else ps.setString(3, realName);
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Artist inserted.\n" : "No rows inserted.\n");

            if (!runLinkWizard) {
                return;
            }

            // --- Link artist -> Album (RecordedBy) ---
            if (!new RelationshipMenu(conn, in).artistHasAlbum(stage, debut)) {
                System.out.println("Artist does not have an album linked.");
                while (true) {
                    System.out.print("Do you want to link this artist to an existing album? (y/n): ");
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
                                new AlbumMenu(conn, in).addAlbum(); // adds Album and gives option to link in that function
                            } else {
                                System.out.println("Cannot link artist. Operation cancelled.\n");
                                return;
                            }
                        }

                        // Finally link artist to album if not already linked
                        if (!new RelationshipMenu(conn, in).albumHasArtist(albumTitle, albumDate, stage, debut)) {
                            new RelationshipMenu(conn, in).linkRecordedBy(stage, debut, albumTitle, albumDate);
                        }
                        break;
                    } else if (linkAlbum.equalsIgnoreCase("n")) {
                        System.out.println("Chose not to link.");
                        System.out.println();
                        break;
                    } else {
                        System.out.println("Invalid choice. Please try again.");
                        System.out.println();
                    }
                }
            }

            // --- Link artist -> Song (PerformedBy) ---
            if (!new RelationshipMenu(conn, in).artistHasSong(stage, debut)) { //If not linked yet
                System.out.println("Artist does not have a song linked."); //Info.

                while (true) {
                    System.out.print("Do you want to link this artist to an existing song? (y/n): "); //Offer link.
                    String linkSong = in.nextLine().trim(); //Read.
                    System.out.println(); //Space.

                    if (linkSong.equalsIgnoreCase("y")) { //Proceed to link
                        String songTitle = Utils.readNonEmptyOrCancel(in, "Song Title to link"); //Title.
                        if (songTitle == null) return; //Cancel.
                        songTitle = songTitle.trim(); //Normalize.

                        java.sql.Date songDate = Utils.readDateOrCancel(in, "Song Release Date (YYYY-MM-DD)"); //Date.
                        if (songDate == null) return; //Cancel.

                        // Ensure the song exists (exact same key)
                        if (!new SongMenu(conn, in).songExists(songTitle, songDate)) { //Not found -> offer to add
                            System.out.print("Song '" + songTitle + "' not found. Do you want to add this song first? (y/n): "); //Prompt add.
                            String input = in.nextLine().trim(); //Read.
                            System.out.println(); //Space.
                            if (input.equalsIgnoreCase("y")) {
                                new SongMenu(conn, in).addSong(false); //Run song wizard (may also link inside).
                            } else {
                                System.out.println("Cannot link artist. Operation cancelled.\n"); //Feedback.
                                return; //Abort linking.
                            }
                        }

                        // Re-check with the same key after wizard (user might have used a different date/title)
                        if (!new SongMenu(conn, in).songExists(songTitle, songDate)) { //Still missing
                            System.out.println("Song still not found with Title='" + songTitle
                                    + "' and Date=" + songDate + ". It may have been created with a different date.\n"
                                    + "Link later via Relationships -> PerformedBy.\n"); //Guidance.
                        } else if (!new RelationshipMenu(conn, in).artistHasSong(stage, debut, songTitle, songDate)) { //Only link if still not linked
                            new RelationshipMenu(conn, in).linkPerformedBy(stage, debut, songTitle, songDate); //Create link.
                        }
                        break;

                    } else if (linkSong.equalsIgnoreCase("n")) {
                        System.out.println("Chose not to link."); //Feedback.
                        System.out.println();//Space.
                        break;
                    } else {
                        System.out.println("Invalid entry. Please try again"); //Retry message.
                        System.out.println(); //Space.
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void editArtist() {
        String oldStage;
        while (true) {
            String s = Utils.readLineOrCancel(in, "Enter StageName to edit (type 'list' to list all; or 'q' to cancel): ");
            if (s == null) return;
            if (s.equalsIgnoreCase("list")) { listArtists(); continue; }
            if (!s.isBlank()) { oldStage = s; break; }
            System.out.println("Value is required. Try again.");
        }

        java.sql.Date oldDebut;
        while (true) {
            String s = Utils.readLineOrCancel(in, "Enter DebutDate YYYY-MM-DD (type 'list' to list all; or 'q' to cancel): ");
            if (s == null) return;
            if (s.equalsIgnoreCase("list")) { listArtists(); continue; }
            try { oldDebut = java.sql.Date.valueOf(s.trim()); break; }
            catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); }
        }

        final String sel = "SELECT StageName, DebutDate, RealName FROM Artist WHERE StageName=? AND DebutDate=?";
        String currStage = null, currReal = null;
        java.sql.Date currDebut = null;
        try (PreparedStatement ps = conn.prepareStatement(sel)) {
            ps.setString(1, oldStage);
            ps.setDate(2, oldDebut);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("No matching artist found.\n");
                    return;
                }
                currStage = rs.getString("StageName");
                currDebut = rs.getDate("DebutDate");
                currReal  = rs.getString("RealName");
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sel);
            Utils.SqlErrorHandler(e);
            return;
        }

        System.out.print("New StageName (Enter SAME value to keep '" + currStage + "', or 'q' to cancel): ");
        String s1 = in.nextLine();
        if (Utils.isCancel(s1)) { System.out.println("(Operation cancelled)\n"); return; }
        String newStage = s1.trim().isEmpty() ? currStage : s1.trim();

        System.out.print("New DebutDate YYYY-MM-DD (Enter SAME value to keep " + currDebut + ", or 'q' to cancel): ");
        String s2 = in.nextLine();
        if (Utils.isCancel(s2)) { System.out.println("(Operation cancelled)\n"); return; }
        java.sql.Date newDebut;
        if (s2.trim().isEmpty()) newDebut = currDebut;
        else {
            try { newDebut = java.sql.Date.valueOf(s2.trim()); }
            catch (IllegalArgumentException iae) {
                System.out.println("Invalid date. Use YYYY-MM-DD.\n");
                return;
            }
        }

        System.out.print("New RealName (Enter SAME value to keep " +
                (currReal == null ? "(NULL)" : "'" + currReal + "'")
                + "; '-' or 'NULL' to set NULL; or 'q' to cancel): ");
        String s3 = in.nextLine();
        if (Utils.isCancel(s3)) { System.out.println("(Operation cancelled)\n"); return; }
        String newReal;
        boolean setNull = s3.equalsIgnoreCase("-") || s3.equalsIgnoreCase("NULL");
        if (s3.trim().isEmpty()) newReal = currReal;
        else if (setNull) newReal = null;
        else newReal = s3.trim();

        Utils.printReview(new String[][]{
                {"Old StageName", oldStage},
                {"Old DebutDate", oldDebut.toString()},
                {"New StageName", newStage},
                {"New DebutDate", newDebut.toString()},
                {"New RealName", (newReal == null ? "" : newReal)}
        });
        if (!Utils.confirmProceed(in, "Apply this update?")) return;

        final String upd = "UPDATE Artist SET StageName=?, DebutDate=?, RealName=? WHERE StageName=? AND DebutDate=?";
        try (PreparedStatement ps = conn.prepareStatement(upd)) {
            ps.setString(1, newStage);
            ps.setDate(2, newDebut);
            if (newReal == null) ps.setNull(3, Types.VARCHAR); else ps.setString(3, newReal);
            ps.setString(4, oldStage);
            ps.setDate(5, oldDebut);
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Artist updated.\n" : "No matching row updated.\n");
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + upd);
            Utils.SqlErrorHandler(e);
        }
    }

    public void listArtists() {
        final String sql = "SELECT StageName, DebutDate, RealName FROM Artist ORDER BY StageName, DebutDate";
        final int w1 = 24, w2 = 12, w3 = 24;
        System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s%n", "StageName", "DebutDate", "RealName");
        System.out.println("-".repeat(w1 + w2 + w3 + 4));
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            boolean any = false;
            while (rs.next()) {
                any = true;
                String stage = rs.getString("StageName");
                Date debut   = rs.getDate("DebutDate");
                String real  = rs.getString("RealName");
                System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s%n",
                        (stage == null ? "" : stage),
                        (debut == null ? "" : debut.toString()),
                        (real == null ? ""  : real));
            }
            if (!any) System.out.println("(no rows)");
            System.out.println();
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void searchArtists() {
        String term = Utils.readLineOrCancel(in, "StageName/RealName contains OR DebutDate YYYY-MM-DD (type 'list' to list all; 'q' to cancel): ");
        if (term == null) return;
        term = term.trim();

        if (term.equalsIgnoreCase("list")) { listArtists(); return; }
        if (term.isEmpty()) {
            System.out.println("(Nothing entered. Type 'list' to show all.)\n");
            return;
        }

        boolean byDate = false;
        java.sql.Date d = null;
        try { d = java.sql.Date.valueOf(term); byDate = true; }
        catch (IllegalArgumentException ignore) {}

        final String sql = byDate
                ? "SELECT StageName, DebutDate, RealName FROM Artist WHERE DebutDate = ? ORDER BY StageName, DebutDate"
                : "SELECT StageName, DebutDate, RealName FROM Artist WHERE StageName LIKE ? OR RealName LIKE ? ORDER BY StageName, DebutDate";

        final int w1 = 24, w2 = 12, w3 = 24;
        System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s%n", "StageName", "DebutDate", "RealName");
        System.out.println("-".repeat(w1 + w2 + w3 + 4));

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (byDate) {
                ps.setDate(1, d);
            } else {
                String like = "%" + term + "%";
                ps.setString(1, like);
                ps.setString(2, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    String stage = rs.getString("StageName");
                    Date debut   = rs.getDate("DebutDate");
                    String real  = rs.getString("RealName");
                    System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s%n",
                            (stage == null ? "" : stage),
                            (debut == null ? "" : debut.toString()),
                            (real == null ? ""  : real));
                }
                if (!any) System.out.println("(no rows)");
                System.out.println();
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void deleteArtist() {
        System.out.print("Type 'list' to view artists first, or press Enter to continue (or 'q' to cancel): ");
        String s0 = in.nextLine().trim();
        if (s0.equalsIgnoreCase("q") || s0.equalsIgnoreCase("quit")
                || s0.equalsIgnoreCase("cancel") || s0.equalsIgnoreCase("back") || s0.equals("0")) {
            System.out.println("(Operation cancelled)\n");
            return;
        }
        if (s0.equalsIgnoreCase("list")) {
            listArtists();
        }

        String stage = Utils.readNonEmptyOrCancel(in, "Artist StageName (to delete)");
        if (stage == null) return;

        java.sql.Date debut = Utils.readDateOrCancel(in, "Artist DebutDate (YYYY-MM-DD)");
        if (debut == null) return;

        System.out.println("WARNING: Deleting may cascade to related rows (RecordedBy/PerformedBy).");
        Utils.printReview(new String[][]{
                {"StageName", stage},
                {"DebutDate", debut.toString()}
        });
        if (!Utils.confirmProceed(in, "Delete this artist?")) return;

        final String sql = "DELETE FROM Artist WHERE StageName=? AND DebutDate=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, stage);
            ps.setDate(2, debut);
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Artist deleted.\n" : "No matching artist (0 rows deleted).\n");
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    public boolean artistExists(String artistName, java.sql.Date debutDate) {
        final String sql = "SELECT 1 FROM Artist WHERE StageName = ? AND DebutDate = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, artistName);
            ps.setDate(2, debutDate);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true if artist exists
            }
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
            return false;
        }
    }
}