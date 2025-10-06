/**
 * RelationshipMenu manages the relationship tables
 * in the MusicStreamCLI database application.
 *
 * This menu allows users to create, view, and delete associations
 * between core entities, reflecting how they connect in the music
 * streaming domain.
 */

package ser322;

import java.sql.*;
import java.util.Scanner;

public class RelationshipMenu {
    private final Connection conn;
    private final Scanner in;

    public RelationshipMenu(Connection conn, Scanner in) {
        this.conn = conn;
        this.in = in;
    }

    public void show() { //Main Relationships menu.
        while (true) { //Loop until user backs out.
            System.out.println("-- Relationships --"); //Header.
            System.out.println("1) ProducedBy (Album to Producer)"); //ProducedBy submenu.
            System.out.println("2) RecordedBy (Album to Artist)"); //RecordedBy submenu.
            System.out.println("3) PerformedBy (Song to Artist)"); //PerformedBy submenu.
            System.out.println("4) Has        (Album to Song + TrackNumber)"); //Has submenu.
            System.out.println("5) BelongsTo  (Song to Genre)"); //BelongsTo submenu.
            System.out.println("0) Back"); //Back to main menu.
            System.out.print("Choose: "); //Prompt.
            String c = in.nextLine().trim(); //Read user input choice.
            System.out.println(); //Spacing line.
            switch (c) { //Switch to based on user selection
                case "1" -> producedByMenu(); //Open ProducedBy submenu.
                case "2" -> recordedByMenu(); //Open RecordedBy submenu.
                case "3" -> performedByMenu(); //Open PerformedBy submenu.
                case "4" -> hasMenu(); //Open Has submenu.
                case "5" -> belongsToMenu(); //Open BelongsTo submenu.
                case "0" -> { return; } //Back.
                default -> System.out.println("Invalid choice."); //User feedback print unknown input.
            }
        }
    }
    // ProducedBy (Album to Producer)

    private void producedByMenu() { //ProducedBy submenu (Add/List/Delete).
        while (true) { //Loop until back.
            System.out.println("-- ProducedBy --"); //Header.
            System.out.println("1) Add producer to album"); //Add link.
            System.out.println("2) List ProducedBy links"); //List links.
            System.out.println("3) Delete link"); //Delete link.
            System.out.println("0) Back"); //Back.
            System.out.print("Choose: "); //Prompt.
            String c = in.nextLine().trim(); //Read choice.
            System.out.println(); //Spacing line.
            switch (c) { //Switch to based on user selection
                case "1" -> addProducedBy(); //Add.
                case "2" -> listProducedBy(); //List.
                case "3" -> deleteProducedBy(); //Delete.
                case "0" -> { return; } //Back.
                default -> System.out.println("Invalid choice."); //User feedback print for invalid choice.
            }
        }
    }

    private void addProducedBy() { //Insert row into ProducedBy.
        String at; //AlbumTitle.
        while (true) {
            String s = Utils.readLineOrCancel(in, "Album Title (type 'list' to list albums; or 'q' to cancel): "); //Prompt title.
            if (s == null) return; //Cancel.
            if (s.equalsIgnoreCase("list")) { listAlbumsQuickView(); continue; } //Show albums.
            at = s; break; //Got value.
        }
        java.sql.Date ad; //AlbumDate.
        while (true) { //Prompt with 'list' option.
            String s = Utils.readLineOrCancel(in, "Album ReleaseDate YYYY-MM-DD (type 'list' to list albums; or 'q' to cancel): "); //Prompt date.
            if (s == null) return; //Cancel.
            if (s.equalsIgnoreCase("list")) { listAlbumsQuickView(); continue; } //Show albums.
            try { ad = java.sql.Date.valueOf(s.trim()); break; } //Parse date.
            catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); } //Retry.
        }
        String pn; //ProducerName.
        while (true) { //Prompt with 'list' option.
            String s = Utils.readLineOrCancel(in, "Producer Name (type 'list' to list producers; or 'q' to cancel): "); //Prompt name.
            if (s == null) return; //Cancel.
            if (s.equalsIgnoreCase("list")) { listProducersQuickView(); continue; } //Show producers.
            pn = s; break; //Got value.
        }

        Utils.printReview(new String[][]{ //Show summary for confirmation
                {"AlbumTitle", at},
                {"AlbumDate", ad.toString()},
                {"ProducerName", pn}
        });
        if (!Utils.confirmProceed(in, "Create this ProducedBy link?")) return; //Ask for confirmation

        final String sql = "INSERT INTO ProducedBy (AlbumTitle, AlbumDate, ProducerName) VALUES (?, ?, ?)"; //Insert SQL statement.
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepared statement.
            ps.setString(1, at); //Bind title.
            ps.setDate(2, ad);   //Bind date.
            ps.setString(3, pn); //Bind producer.
            int rows = ps.executeUpdate(); //Execute update.
            System.out.println(rows == 1 ? "Link inserted.\n" : "No rows inserted.\n"); //User feedback.
        } catch (SQLException e) { //SQL error.
            System.err.println("SQL attempted: " + sql); //Show attempted SQL.
            Utils.SqlErrorHandler(e); //Friendly diagnostics
        }
    }

    public void linkProducedBy(String producerName, String albumTitle, Date releaseDate) {
        final String sql = "INSERT INTO ProducedBy (ProducerName, AlbumTitle, AlbumDate) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, producerName);
            ps.setString(2, albumTitle);
            ps.setDate(3, releaseDate);
            ps.executeUpdate();
            System.out.println("Producer linked to album.\n");
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void listProducedBy() { //List all ProducedBy rows.
        final String sql = "SELECT AlbumTitle, AlbumDate, ProducerName FROM ProducedBy ORDER BY AlbumTitle, AlbumDate, ProducerName"; //Select SQL statement.
        final int w1 = 30, w2 = 12, w3 = 30; //Column widths.
        System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s%n", "AlbumTitle", "AlbumDate", "ProducerName"); //Header.
        System.out.println("-".repeat(w1 + w2 + w3 + 4)); //Add rule line
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) { //Prepared statement for Query result.
            boolean any = false; //Set Any to false for emptiness.
            while (rs.next()) { //While loop to iterate rows.
                any = true; //Found at least one.
                System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s%n", //Print out row.
                        rs.getString(1), rs.getDate(2), rs.getString(3));
            }
            if (!any) System.out.println("(no rows)"); //User feedback print for empty rows.
            System.out.println(); //Spacing line.
        } catch (SQLException e) { //Error.
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            Utils.SqlErrorHandler(e); //User Friendly hints.
        }
    }

    private void deleteProducedBy() { //Delete ProducedBy row by (composite key).
        System.out.print("Type 'list' to view links first, or press Enter to continue (or 'q' to cancel): "); //Prompt list.
        String s0 = in.nextLine().trim(); //Read user input.

        // Only treat explicit cancel words as cancel; Enter should continue
        if (s0.equalsIgnoreCase("q") || s0.equalsIgnoreCase("quit")
                || s0.equalsIgnoreCase("cancel") || s0.equals("0")
                || s0.equalsIgnoreCase("back")) { System.out.println("(Operation cancelled)\n"); return; } //Cancel.
        if (s0.equalsIgnoreCase("list")) listProducedBy(); //List first.

        String at = Utils.readNonEmptyOrCancel(in, "Album Title (to unlink)"); //AlbumTitle.
        if (at == null) return; //Cancel.
        java.sql.Date ad = Utils.readDateOrCancel(in, "Album ReleaseDate (YYYY-MM-DD)"); //AlbumDate.
        if (ad == null) return; //Cancel.
        String pn = Utils.readNonEmptyOrCancel(in, "Producer Name (to unlink)"); //ProducerName.
        if (pn == null) return; //Cancel.

        Utils.printReview(new String[][]{ //Display summary for user before committing.
                {"AlbumTitle", at},
                {"AlbumDate", ad.toString()},
                {"ProducerName", pn}
        });
        if (!Utils.confirmProceed(in, "Delete this ProducedBy link?")) return; //Require user confirmation.

        final String sql = "DELETE FROM ProducedBy WHERE AlbumTitle=? AND AlbumDate=? AND ProducerName=?"; //Delete SQL statement.
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepared statement.
            ps.setString(1, at); //Bind.
            ps.setDate(2, ad);   //Bind.
            ps.setString(3, pn); //Bind.
            int rows = ps.executeUpdate(); //Execute.
            System.out.println(rows == 1 ? "Link deleted.\n" : "No matching link.\n"); //User feedback print.
        } catch (SQLException e) { //Error.
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            Utils.SqlErrorHandler(e); //User Friendly hints.
        }
    }



    // RecordedBy (Album to Artist)

    private void recordedByMenu() { //RecordedBy submenu (Add/List/Delete).
        while (true) { //Loop until back.
            System.out.println("-- RecordedBy --"); //Header.
            System.out.println("1) Add artist to album"); //Add link.
            System.out.println("2) List RecordedBy links"); //List links.
            System.out.println("3) Delete link"); //Delete link.
            System.out.println("0) Back"); //Back.
            System.out.print("Choose: "); //Prompt.
            String c = in.nextLine().trim(); //Read choice.
            System.out.println(); //Spacing line.
            switch (c) { //Dispatch.
                case "1" -> addRecordedBy(); //Add.
                case "2" -> listRecordedBy(); //List.
                case "3" -> deleteRecordedBy(); //Delete.
                case "0" -> { return; } //Back.
                default -> System.out.println("Invalid choice."); //Feedback.
            }
        }
    }

    private void addRecordedBy() { //Insert row into RecordedBy.
        String at; //AlbumTitle.
        while (true) {
            String s = Utils.readLineOrCancel(in, "Album Title (type 'list' to list albums; or 'q' to cancel): "); //Prompt title.
            if (s == null) return; //Cancel.
            if (s.equalsIgnoreCase("list")) { listAlbumsQuickView(); continue; } //Show albums.
            at = s; break; //Got title.
        }
        java.sql.Date ad; //AlbumDate.
        while (true) {
            String s = Utils.readLineOrCancel(in, "Album ReleaseDate YYYY-MM-DD (type 'list' to list albums; or 'q' to cancel): "); //Prompt date.
            if (s == null) return; //Cancel.
            if (s.equalsIgnoreCase("list")) { listAlbumsQuickView(); continue; } //Show albums.
            try { ad = java.sql.Date.valueOf(s.trim()); break; } //Parse.
            catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); } //Retry.
        }
        String an; //ArtistName.
        while (true) {
            String s = Utils.readLineOrCancel(in, "Artist StageName (type 'list' to list artists; or 'q' to cancel): "); //Prompt name.
            if (s == null) return; //Cancel.
            if (s.equalsIgnoreCase("list")) { listArtistsQuickView(); continue; } //Show artists.
            an = s; break; //Got name.
        }
        java.sql.Date dd; //ArtistDebut.
        while (true) {
            String s = Utils.readLineOrCancel(in, "Artist DebutDate YYYY-MM-DD (type 'list' to list artists; or 'q' to cancel): "); //Prompt debut.
            if (s == null) return; //Cancel.
            if (s.equalsIgnoreCase("list")) { listArtistsQuickView(); continue; } //Show artists.
            try { dd = java.sql.Date.valueOf(s.trim()); break; } //Parse.
            catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); } //Retry.
        }

        Utils.printReview(new String[][]{ //Display summary for user before committing.
                {"AlbumTitle", at},
                {"AlbumDate", ad.toString()},
                {"ArtistName", an},
                {"ArtistDebut", dd.toString()}
        });
        if (!Utils.confirmProceed(in, "Create this RecordedBy link?")) return; //Require user confirmation.

        final String sql = "INSERT INTO RecordedBy (AlbumTitle, AlbumDate, ArtistName, ArtistDebut) VALUES (?, ?, ?, ?)"; //Insert SQL statement.
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepared Statement.
            ps.setString(1, at); //Bind.
            ps.setDate(2, ad);   //Bind.
            ps.setString(3, an); //Bind.
            ps.setDate(4, dd);   //Bind.
            int rows = ps.executeUpdate(); //Exec.
            System.out.println(rows == 1 ? "Link inserted.\n" : "No rows inserted.\n"); //User feedback print.
        } catch (SQLException e) { //Error.
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            Utils.SqlErrorHandler(e); //User Friendly hints.
        }
    }

    public void linkRecordedBy(String artistName, java.sql.Date debutDate, String albumTitle, java.sql.Date albumDate) {
        final String sql = "INSERT INTO RecordedBy (ArtistName, ArtistDebut, AlbumTitle, AlbumDate) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, artistName);
            ps.setDate(2, debutDate);
            ps.setString(3, albumTitle);
            ps.setDate(4, albumDate);
            ps.executeUpdate();
            System.out.println("Artist linked to album.\n");
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void listRecordedBy() { //List all RecordedBy rows.
        final String sql = "SELECT AlbumTitle, AlbumDate, ArtistName, ArtistDebut FROM RecordedBy ORDER BY AlbumTitle, AlbumDate, ArtistName, ArtistDebut"; //Select.
        final int w1 = 30, w2 = 12, w3 = 24, w4 = 12; //Column widths.
        System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s  %-" + w4 + "s%n", "AlbumTitle", "AlbumDate", "ArtistName", "ArtistDebut"); //Header.
        System.out.println("-".repeat(w1 + w2 + w3 + w4 + 6)); //Add rule line
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) { //PS + RS.
            boolean any = false; //Set Any to false for emptiness.
            while (rs.next()) { //While loop to iterate rows.
                any = true;
                System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s  %-" + w4 + "s%n",
                        rs.getString(1), rs.getDate(2), rs.getString(3), rs.getDate(4)); //Print.
            }
            if (!any) System.out.println("(no rows)"); //Empty.
            System.out.println(); //Space.
        } catch (SQLException e) { //Error.
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            Utils.SqlErrorHandler(e); //User Friendly hints.
        }
    }

    private void deleteRecordedBy() { //Delete by composite key.
        System.out.print("Type 'list' to view links first, or press Enter to continue (or 'q' to cancel): "); //Prompt list.
        String s0 = in.nextLine().trim(); //Read.
        if (s0.equalsIgnoreCase("q") || s0.equalsIgnoreCase("quit")
                || s0.equalsIgnoreCase("cancel") || s0.equals("0")
                || s0.equalsIgnoreCase("back")) { System.out.println("(Operation cancelled)\n"); return; } //Cancel.
        if (s0.equalsIgnoreCase("list")) listRecordedBy(); //List.

        String at = Utils.readNonEmptyOrCancel(in, "Album Title (to unlink)"); //AlbumTitle.
        if (at == null) return;
        java.sql.Date ad = Utils.readDateOrCancel(in, "Album ReleaseDate (YYYY-MM-DD)"); //AlbumDate.
        if (ad == null) return;
        String an = Utils.readNonEmptyOrCancel(in, "Artist StageName (to unlink)"); //ArtistName.
        if (an == null) return;
        java.sql.Date dd = Utils.readDateOrCancel(in, "Artist DebutDate (YYYY-MM-DD)"); //ArtistDebut.
        if (dd == null) return;

        Utils.printReview(new String[][]{ //Display summary for user before committing.
                {"AlbumTitle", at},
                {"AlbumDate", ad.toString()},
                {"ArtistName", an},
                {"ArtistDebut", dd.toString()}
        });
        if (!Utils.confirmProceed(in, "Delete this RecordedBy link?")) return; //Require user confirmation.

        final String sql = "DELETE FROM RecordedBy WHERE AlbumTitle=? AND AlbumDate=? AND ArtistName=? AND ArtistDebut=?"; //Delete SQL.
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //PS.
            ps.setString(1, at); //Bind.
            ps.setDate(2, ad); //Bind.
            ps.setString(3, an); //Bind.
            ps.setDate(4, dd); //Bind.
            int rows = ps.executeUpdate();  //Execute
            System.out.println(rows == 1 ? "Link deleted.\n" : "No matching link.\n"); //User feedback print.
        } catch (SQLException e) { //Error.
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            Utils.SqlErrorHandler(e); //User Friendly hints.
        }
    }



    // PerformedBy (Song to Artist)

    private void performedByMenu() { //PerformedBy submenu (Add/List/Delete).
        while (true) { //Loop until back.
            System.out.println("-- PerformedBy --"); //Header.
            System.out.println("1) Add artist to song"); //Add link.
            System.out.println("2) List PerformedBy links"); //List.
            System.out.println("3) Delete link"); //Delete.
            System.out.println("0) Back"); //Back.
            System.out.print("Choose: "); //Prompt.
            String c = in.nextLine().trim(); //Read.
            System.out.println(); //Space.
            switch (c) { //Dispatch.
                case "1" -> addPerformedBy(); //Add.
                case "2" -> listPerformedBy(); //List.
                case "3" -> deletePerformedBy(); //Delete.
                case "0" -> { return; } //Back.
                default -> System.out.println("Invalid choice."); //Feedback.
            }
        }
    }

    private void addPerformedBy() { //INSERT into performedBy. User prompts for each section and option to quit during entry.
        String st; //SongTitle.
        while (true) {
            String s = Utils.readLineOrCancel(in, "Song Title (type 'list' to list songs; or 'q' to cancel): "); //Prompt title.
            if (s == null) return; //Cancel.
            if (s.equalsIgnoreCase("list")) { listSongsQuickView(); continue; } //Show songs.
            st = s; break; //Got value.
        }
        java.sql.Date sd; //SongDate.
        while (true) {
            String s = Utils.readLineOrCancel(in, "Song ReleaseDate YYYY-MM-DD (type 'list' to list songs; or 'q' to cancel): "); //Prompt date.
            if (s == null) return; //Cancel.
            if (s.equalsIgnoreCase("list")) { listSongsQuickView(); continue; } //Show songs.
            try { sd = java.sql.Date.valueOf(s.trim()); break; } //Parse date.
            catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); } //Retry.
        }
        String an; //ArtistName.
        while (true) {
            String s = Utils.readLineOrCancel(in, "Artist StageName (type 'list' to list artists; or 'q' to cancel): "); //Prompt name.
            if (s == null) return; //Cancel.
            if (s.equalsIgnoreCase("list")) { listArtistsQuickView(); continue; } //Show artists.
            an = s; break; //Got value.
        }
        java.sql.Date dd; //ArtistDebut.
        while (true) {
            String s = Utils.readLineOrCancel(in, "Artist DebutDate YYYY-MM-DD (type 'list' to list artists; or 'q' to cancel): "); //Prompt date.
            if (s == null) return; //Cancel.
            if (s.equalsIgnoreCase("list")) { listArtistsQuickView(); continue; } //Show artists.
            try { dd = java.sql.Date.valueOf(s.trim()); break; } //Parse date.
            catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); } //Retry.
        }

        Utils.printReview(new String[][]{ //Display summary for user before committing.
                {"SongTitle", st},
                {"SongDate", sd.toString()},
                {"ArtistName", an},
                {"ArtistDebut", dd.toString()}
        });
        if (!Utils.confirmProceed(in, "Create this PerformedBy link?")) return; //Require user confirmation.

        final String sql = "INSERT INTO PerformedBy (SongTitle, SongDate, ArtistName, ArtistDebut) VALUES (?, ?, ?, ?)";  //SQL Insert statement
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //PS.
            ps.setString(1, st); //Bind.
            ps.setDate(2, sd); //Bind.
            ps.setString(3, an); //Bind.
            ps.setDate(4, dd); //Bind.
            int rows = ps.executeUpdate(); //Execute.
            System.out.println(rows == 1 ? "Link inserted.\n" : "No rows inserted.\n"); //User feedback print.
        } catch (SQLException e) { System.err.println("SQL attempted: " + sql); Utils.SqlErrorHandler(e); } //User Friendly SQL error hints.
    }

    public void linkPerformedBy(String artistName, java.sql.Date artistDebut,
                                String songTitle, java.sql.Date songDate) {
        final String exists = "SELECT 1 FROM PerformedBy WHERE SongTitle=? AND SongDate=? AND ArtistName=? AND ArtistDebut=?";
        try (PreparedStatement ps = conn.prepareStatement(exists)) {
            ps.setString(1, songTitle);
            ps.setDate(2, songDate);
            ps.setString(3, artistName);
            ps.setDate(4, artistDebut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Link already exists (no changes).\n");
                    return;
                }
            }
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + exists);
            Utils.SqlErrorHandler(e);
            return;
        }

        final String sql = "INSERT INTO PerformedBy (SongTitle, SongDate, ArtistName, ArtistDebut) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, songTitle);
            ps.setDate(2, songDate);
            ps.setString(3, artistName);
            ps.setDate(4, artistDebut);
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Artist linked to song.\n" : "No link created.\n");
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void listPerformedBy() { //Select to List PerformedBy and print for user.
        final String sql = "SELECT SongTitle, SongDate, ArtistName, ArtistDebut FROM PerformedBy ORDER BY SongTitle, SongDate, ArtistName, ArtistDebut"; //SQL statement for list.
        final int w1 = 30, w2 = 12, w3 = 24, w4 = 12; //Column widths for printing.
        System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s  %-" + w4 + "s%n", "SongTitle", "SongDate", "ArtistName", "ArtistDebut"); //Header row.
        System.out.println("-".repeat(w1 + w2 + w3 + w4 + 6)); //Add rule line.
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) { //Prepared statement for query
            boolean any = false; //Set Any to false for emptiness.
            while (rs.next()) { //While loop to iterate rows.
                any = true; //If found at least one set Any to True.
                System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s  %-" + w4 + "s%n", //Print out row.
                        rs.getString(1), rs.getDate(2), rs.getString(3), rs.getDate(4));
            }
            if (!any) System.out.println("(no rows)"); //User feedback print for empty rows.
            System.out.println(); //Spacing line.
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            Utils.SqlErrorHandler(e); } //User Friendly hints.
    }

    private void deletePerformedBy() { //Delete PerformedBy composite key.
        System.out.print("Type 'list' to view links first, or press Enter to continue (or 'q' to cancel): "); //Prompt list.
        String s0 = in.nextLine().trim(); //Read.
        if (s0.equalsIgnoreCase("q") || s0.equalsIgnoreCase("quit") || s0.equalsIgnoreCase("cancel")
                || s0.equalsIgnoreCase("back") || s0.equals("0")) { System.out.println("(Operation cancelled)\n"); return; } //Explicit cancel only.
        if (s0.equalsIgnoreCase("list")) listPerformedBy(); //List.

        String st = Utils.readNonEmptyOrCancel(in, "Song Title (to unlink)"); //SongTitle.
        if (st == null) return;
        java.sql.Date sd = Utils.readDateOrCancel(in, "Song ReleaseDate (YYYY-MM-DD)"); //SongDate.
        if (sd == null) return;
        String an = Utils.readNonEmptyOrCancel(in, "Artist StageName (to unlink)"); //ArtistName.
        if (an == null) return;
        java.sql.Date dd = Utils.readDateOrCancel(in, "Artist DebutDate (YYYY-MM-DD)"); //ArtistDebut.
        if (dd == null) return;

        Utils.printReview(new String[][]{ //Display summary for user before committing.
                {"SongTitle", st},
                {"SongDate", sd.toString()},
                {"ArtistName", an},
                {"ArtistDebut", dd.toString()}
        });
        if (!Utils.confirmProceed(in, "Delete this PerformedBy link?")) return; //Require user confirmation.

        final String sql = "DELETE FROM PerformedBy WHERE SongTitle=? AND SongDate=? AND ArtistName=? AND ArtistDebut=?"; //SQL statement using composite PK
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepared statement for delete
            ps.setString(1, st); //Bind SongTitle.
            ps.setDate(2, sd); //Bind SongDate.
            ps.setString(3, an); //Bind ArtistName.
            ps.setDate(4, dd); //Bind Debut.
            int rows = ps.executeUpdate(); //Execute.
            System.out.println(rows == 1 ? "Link deleted.\n" : "No matching link.\n"); //User feedback print
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);  //Show attempted SQL
            Utils.SqlErrorHandler(e); } //User-friendly hints
    }


    // Has (Album to Song (+ TrackNumber))
    private void hasMenu() { //Has submenu (Add/List/Delete).
        while (true) { //Loop until back.
            System.out.println("-- Has (album tracks) --"); //Header.
            System.out.println("1) Add song to album (with track)"); //Add link.
            System.out.println("2) List Has links"); //List.
            System.out.println("3) Delete link"); //Delete.
            System.out.println("0) Back"); //Back.
            System.out.print("Choose: "); //Prompt.
            String c = in.nextLine().trim(); //Read.
            System.out.println(); //Space.
            switch (c) { //Dispatch.
                case "1" -> addHas(); //Add.
                case "2" -> listHas(); //List.
                case "3" -> deleteHas(); //Delete.
                case "0" -> { return; } //Back.
                default -> System.out.println("Invalid choice."); //Feedback.
            }
        }
    }

    private void addHas() { //Insert into Has.
        String at; //AlbumTitle.
        while (true) {
            String s = Utils.readLineOrCancel(in, "Album Title (type 'list' to list albums; or 'q' to cancel): "); //Prompt title.
            if (s == null) return; //Cancel.
            if (s.equalsIgnoreCase("list")) { listAlbumsQuickView(); continue; } //Show albums.
            at = s; break; //Got value.
        }
        java.sql.Date ad; //AlbumDate.
        while (true) {
            String s = Utils.readLineOrCancel(in, "Album ReleaseDate YYYY-MM-DD (type 'list' to list albums; or 'q' to cancel): "); //Prompt date.
            if (s == null) return; //Cancel.
            if (s.equalsIgnoreCase("list")) { listAlbumsQuickView(); continue; } //Show albums.
            try { ad = java.sql.Date.valueOf(s.trim()); break; } //Parse date.
            catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); } //Retry.
        }
        String st; //SongTitle.
        while (true) {
            String s = Utils.readLineOrCancel(in, "Song Title (type 'list' to list songs; or 'q' to cancel): "); //Prompt title.
            if (s == null) return; //Cancel.
            if (s.equalsIgnoreCase("list")) { listSongsQuickView(); continue; } //Show songs.
            st = s; break; //Got value.
        }
        java.sql.Date sd; //SongDate.
        while (true) {
            String s = Utils.readLineOrCancel(in, "Song ReleaseDate YYYY-MM-DD (type 'list' to list songs; or 'q' to cancel): "); //Prompt date.
            if (s == null) return; //Cancel.
            if (s.equalsIgnoreCase("list")) { listSongsQuickView(); continue; } //Show songs.
            try { sd = java.sql.Date.valueOf(s.trim()); break; } //Parse date.
            catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); } //Retry.
        }
        Integer tn = Utils.readIntOrCancel(in, "TrackNumber (positive integer)"); //TrackNumber.
        if (tn == null) return; //Cancel.

        Utils.printReview(new String[][]{ //Display summary for user before committing.
                {"AlbumTitle", at},
                {"AlbumDate", ad.toString()},
                {"SongTitle", st},
                {"SongDate", sd.toString()},
                {"TrackNumber", String.valueOf(tn)}
        });
        if (!Utils.confirmProceed(in, "Create this Has link?")) return; //Require user confirmation.

        final String sql = "INSERT INTO Has (AlbumTitle, AlbumDate, SongTitle, SongDate, TrackNumber) VALUES (?, ?, ?, ?, ?)"; //SQL Insert statement
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //PS.
            ps.setString(1, at); //Bind AlbumTitle.
            ps.setDate(2, ad); //Bind AlbumDate.
            ps.setString(3, st); //Bind SongTitle.
            ps.setDate(4, sd); //Bind SongDate.
            ps.setInt(5, tn); //Bind TrackNumber.
            int rows = ps.executeUpdate(); //Execute.
            System.out.println(rows == 1 ? "Link inserted.\n" : "No rows inserted.\n"); //User feedback print.
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);  //Show attempted SQL
            Utils.SqlErrorHandler(e); } //User Friendly SQL error hints.
    }

    public void linkHas(String songTitle, java.sql.Date songDate,
                                String albumTitle, java.sql.Date albumDate,
                                int trackNumber) {
        final String sql = "INSERT INTO Has (AlbumTitle, AlbumDate, SongTitle, SongDate, TrackNumber) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, albumTitle);
            ps.setDate(2, albumDate);
            ps.setString(3, songTitle);
            ps.setDate(4, songDate);
            ps.setInt(5, trackNumber);
            ps.executeUpdate();
            System.out.println("Song linked to album with TrackNumber " + trackNumber + ".\n");
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void listHas() { //List Has.
        final String sql = "SELECT AlbumTitle, AlbumDate, SongTitle, SongDate, TrackNumber FROM Has ORDER BY AlbumTitle, AlbumDate, TrackNumber, SongTitle, SongDate"; //SQL statement for list.
        final int w1 = 30, w2 = 12, w3 = 30, w4 = 12, w5 = 5; //Column widths for printing.
        System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w5 + "s  %-" + w3 + "s  %-" + w4 + "s%n",
                "AlbumTitle", "AlbumDate", "Track", "SongTitle", "SongDate"); //Header row.
        System.out.println("-".repeat(w1 + w2 + w3 + w4 + w5 + 8)); //Add rule line.
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) { //Prepared statement for query
            boolean any = false; //Set Any to false for emptiness.
            while (rs.next()) { //While loop to iterate rows.
                any = true; //If found at least one set Any to True.
                System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w5 + "d  %-" + w3 + "s  %-" + w4 + "s%n",
                        rs.getString(1), rs.getDate(2), rs.getInt(5), rs.getString(3), rs.getDate(4)); //Print out row.
            }
            if (!any) System.out.println("(no rows)"); //User feedback print for empty rows.
            System.out.println(); //Spacing line.
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            Utils.SqlErrorHandler(e); } //User Friendly hints.
    }

    private void deleteHas() { //Delete Has composite key.
        System.out.print("Type 'list' to view links first, or press Enter to continue (or 'q' to cancel): "); //Prompt list.
        String s0 = in.nextLine().trim(); //Read.
        if (s0.equalsIgnoreCase("q") || s0.equalsIgnoreCase("quit") || s0.equalsIgnoreCase("cancel")
                || s0.equalsIgnoreCase("back") || s0.equals("0")) { System.out.println("(Operation cancelled)\n"); return; } //Explicit cancel.
        if (s0.equalsIgnoreCase("list")) listHas(); //List.

        String at = Utils.readNonEmptyOrCancel(in, "Album Title (to unlink)"); //AlbumTitle.
        if (at == null) return;
        java.sql.Date ad = Utils.readDateOrCancel(in, "Album ReleaseDate (YYYY-MM-DD)"); //AlbumDate.
        if (ad == null) return;
        String st = Utils.readNonEmptyOrCancel(in, "Song Title (to unlink)"); //SongTitle.
        if (st == null) return;
        java.sql.Date sd = Utils.readDateOrCancel(in, "Song ReleaseDate (YYYY-MM-DD)"); //SongDate.
        if (sd == null) return;

        Utils.printReview(new String[][]{ //Display summary for user before committing.
                {"AlbumTitle", at},
                {"AlbumDate", ad.toString()},
                {"SongTitle", st},
                {"SongDate", sd.toString()}
        });
        if (!Utils.confirmProceed(in, "Delete this Has link?")) return; //Require user confirmation.

        final String sql = "DELETE FROM Has WHERE AlbumTitle=? AND AlbumDate=? AND SongTitle=? AND SongDate=?"; //SQL statement using composite PK
        try (PreparedStatement ps = conn.prepareStatement(sql)) { //Prepared statement for delete
            ps.setString(1, at); //Bind AlbumTitle.
            ps.setDate(2, ad); //Bind AlbumDate.
            ps.setString(3, st); //Bind SongTitle.
            ps.setDate(4, sd); //Bind SongDate.
            int rows = ps.executeUpdate(); //Execute.
            System.out.println(rows == 1 ? "Link deleted.\n" : "No matching link.\n"); //User feedback print
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql); //Show attempted SQL
            Utils.SqlErrorHandler(e); } //User-friendly hints
    }


    //BelongsTo (Song to Genre)
    private void belongsToMenu() { //BelongsTo submenu (Add/List/Delete).
        while (true) { //Loop until back.
            System.out.println("-- BelongsTo (song genres) --"); //Header.
            System.out.println("1) Tag song with genre"); //Add link.
            System.out.println("2) List BelongsTo links"); //List links.
            System.out.println("3) Delete link"); //Delete link.
            System.out.println("0) Back"); //Back.
            System.out.print("Choose: "); //Prompt.
            String c = in.nextLine().trim(); //Read.
            System.out.println(); //Space.
            switch (c) { //Dispatch.
                case "1" -> addBelongsTo(); //Add.
                case "2" -> listBelongsTo(); //List.
                case "3" -> deleteBelongsTo(); //Delete.
                case "0" -> { return; } //Back.
                default -> System.out.println("Invalid choice."); //Feedback.
            }
        }
    }

    private void addBelongsTo() { // Insert row into BelongsTo
        String st; // SongTitle
        while (true) {
            String s = Utils.readLineOrCancel(in, "Song Title (type 'list' to list songs; or 'q' to cancel): ");
            if (s == null) return; // Cancel
            if (s.equalsIgnoreCase("list")) { listSongsQuickView(); continue; } // Show songs
            st = s; break; // Got song title
        }

        java.sql.Date sd; // SongDate
        while (true) {
            String s = Utils.readLineOrCancel(in, "Song ReleaseDate YYYY-MM-DD (type 'list' to list songs; or 'q' to cancel): ");
            if (s == null) return; // Cancel
            if (s.equalsIgnoreCase("list")) { listSongsQuickView(); continue; } // Show songs
            try { sd = java.sql.Date.valueOf(s.trim()); break; } // Parse date
            catch (IllegalArgumentException iae) { System.out.println("Invalid date. Use YYYY-MM-DD."); } // Retry
        }

        String gn; // GenreName
        while (true) {
            String s = Utils.readLineOrCancel(in, "Genre Name (type 'list' to list genres; or 'q' to cancel): ");
            if (s == null) return; // Cancel
            if (s.equalsIgnoreCase("list")) { new GenreMenu(conn, in).listGenres(); continue; } // Show genres
            gn = s; break; // Got genre name
        }

        Utils.printReview(new String[][]{ // Display summary before committing
                {"SongTitle", st},
                {"SongDate", sd.toString()},
                {"GenreName", gn}
        });
        if (!Utils.confirmProceed(in, "Create this BelongsTo link?")) return; // Require confirmation

        final String sql = "INSERT INTO BelongsTo (SongTitle, SongDate, GenreName) VALUES (?, ?, ?)"; // Insert SQL
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, st); // Bind
            ps.setDate(2, sd);   // Bind
            ps.setString(3, gn); // Bind
            int rows = ps.executeUpdate(); // Execute
            System.out.println(rows == 1 ? "Link inserted.\n" : "No rows inserted.\n"); // Feedback
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql); // Show attempted SQL
            Utils.SqlErrorHandler(e); // Friendly hints
        }
    }

    public void linkBelongsTo(String songTitle, java.sql.Date songDate, String genreName) {
        final String sql = "INSERT INTO BelongsTo (SongTitle, SongDate, GenreName) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, songTitle);
            ps.setDate(2, songDate);
            ps.setString(3, genreName);
            ps.executeUpdate();
            System.out.println("Song linked to genre.\n");
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void listBelongsTo() { // List all BelongsTo rows
        final String sql = "SELECT SongTitle, SongDate, GenreName FROM BelongsTo ORDER BY SongTitle, SongDate, GenreName";
        final int w1 = 30, w2 = 12, w3 = 24; // Column widths
        System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s%n", "SongTitle", "SongDate", "GenreName"); // Header
        System.out.println("-".repeat(w1 + w2 + w3 + 4)); // Rule line

        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("%-" + w1 + "s  %-" + w2 + "s  %-" + w3 + "s%n",
                        rs.getString(1), rs.getDate(2), rs.getString(3));
            }
            if (!any) System.out.println("(no rows)");
            System.out.println();
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }
    private void deleteBelongsTo() { // Delete a Song–Genre link
        System.out.print("Type 'list' to view links first, or press Enter to continue (or 'q' to cancel): ");
        String s0 = in.nextLine().trim();
        if (s0.equalsIgnoreCase("q") || s0.equalsIgnoreCase("quit")
                || s0.equalsIgnoreCase("cancel") || s0.equals("0")
                || s0.equalsIgnoreCase("back")) {
            System.out.println("(Operation cancelled)\n");
            return;
        }
        if (s0.equalsIgnoreCase("list")) listBelongsTo(); //Use listBelongsTo() function

        String st = Utils.readNonEmptyOrCancel(in, "Song Title (to unlink)");
        if (st == null) return;

        java.sql.Date sd = Utils.readDateOrCancel(in, "Song Release Date (YYYY-MM-DD)");
        if (sd == null) return;

        String gn = Utils.readNonEmptyOrCancel(in, "Genre Name (to unlink)");
        if (gn == null) return;

        // Print summary for user confirmation
        Utils.printReview(new String[][]{
                {"SongTitle", st},
                {"SongDate", sd.toString()},
                {"GenreName", gn}
        });

        if (!Utils.confirmProceed(in, "Delete this BelongsTo link?")) return;

        final String sql = "DELETE FROM BelongsTo WHERE SongTitle=? AND SongDate=? AND GenreName=?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, st);
            ps.setDate(2, sd);
            ps.setString(3, gn);
            int rows = ps.executeUpdate();
            System.out.println(rows == 1 ? "Link deleted.\n" : "No matching link.\n");
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    //QuickView list helpers

    private void listAlbumsQuickView() { //QuickView albums (Title + ReleaseDate).
        final String sql = "SELECT Title, ReleaseDate FROM Album ORDER BY Title, ReleaseDate"; //Select.
        final int w1 = 30, w2 = 12; //Widths.
        System.out.printf("%-" + w1 + "s  %-" + w2 + "s%n", "Title", "ReleaseDate"); //Header.
        System.out.println("-".repeat(w1 + w2 + 2)); //Rule.
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) { //PS + RS.
            boolean any = false; //Flag.
            while (rs.next()) { any = true; System.out.printf("%-" + w1 + "s  %-" + w2 + "s%n",
                    rs.getString(1), rs.getDate(2)); } //Print.
            if (!any) System.out.println("(no rows)"); //Empty.
            System.out.println(); //Space.
        } catch (SQLException e) { System.err.println("SQL attempted: " + sql); Utils.SqlErrorHandler(e); } //Error.
    }

    private void listArtistsQuickView() { //QuickView artists (StageName + DebutDate).
        final String sql = "SELECT StageName, DebutDate FROM Artist ORDER BY StageName, DebutDate"; //Select.
        final int w1 = 24, w2 = 12; //Widths.
        System.out.printf("%-" + w1 + "s  %-" + w2 + "s%n", "StageName", "DebutDate"); //Header.
        System.out.println("-".repeat(w1 + w2 + 2)); //Rule.
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            boolean any = false;
            while (rs.next()) { any = true; System.out.printf("%-" + w1 + "s  %-" + w2 + "s%n",
                    rs.getString(1), rs.getDate(2)); }
            if (!any) System.out.println("(no rows)");
            System.out.println();
        } catch (SQLException e) { System.err.println("SQL attempted: " + sql); Utils.SqlErrorHandler(e); }
    }

    private void listSongsQuickView() { //QuickView songs (Title + ReleaseDate).
        final String sql = "SELECT Title, ReleaseDate FROM Song ORDER BY Title, ReleaseDate"; //Select.
        final int w1 = 30, w2 = 12; //Widths.
        System.out.printf("%-" + w1 + "s  %-" + w2 + "s%n", "Title", "ReleaseDate"); //Header.
        System.out.println("-".repeat(w1 + w2 + 2)); //Rule.
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            boolean any = false;
            while (rs.next()) { any = true; System.out.printf("%-" + w1 + "s  %-" + w2 + "s%n",
                    rs.getString(1), rs.getDate(2)); }
            if (!any) System.out.println("(no rows)");
            System.out.println();
        } catch (SQLException e) { System.err.println("SQL attempted: " + sql); Utils.SqlErrorHandler(e); }
    }

    private void listProducersQuickView() { //QuickView producers (Name).
        final String sql = "SELECT Name FROM Producer ORDER BY Name"; //Select.
        final int w1 = 30; //Width.
        System.out.printf("%-" + w1 + "s%n", "Name"); //Header.
        System.out.println("-".repeat(w1)); //Rule.
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            boolean any = false;
            while (rs.next()) { any = true; System.out.printf("%-" + w1 + "s%n", rs.getString(1)); }
            if (!any) System.out.println("(no rows)");
            System.out.println();
        } catch (SQLException e) { System.err.println("SQL attempted: " + sql); Utils.SqlErrorHandler(e); }
    }

    private void listGenresQuickView() { //QuickView genres (Name).
        final String sql = "SELECT Name FROM Genre ORDER BY Name"; //Select.
        final int w1 = 20; //Width.
        System.out.printf("%-" + w1 + "s%n", "Name"); //Header.
        System.out.println("-".repeat(w1)); //Rule.
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            boolean any = false;
            while (rs.next()) { any = true; System.out.printf("%-" + w1 + "s%n", rs.getString(1)); }
            if (!any) System.out.println("(no rows)");
            System.out.println();
        } catch (SQLException e) { System.err.println("SQL attempted: " + sql); Utils.SqlErrorHandler(e); }
    }

    //Linkage checking methods for entities/relations.
    public boolean albumHasProducer(String title, java.sql.Date releaseDate) {
        final String sql = "SELECT 1 FROM ProducedBy WHERE AlbumTitle = ? AND AlbumDate = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setDate(2, releaseDate);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true if there is at least one linked producer
            }
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
            return false; // assume false on error
        }
    }

    public boolean albumHasProducer(String title, java.sql.Date releaseDate, String producerName) {
        final String sql = "SELECT 1 FROM ProducedBy WHERE AlbumTitle = ? AND AlbumDate = ? AND ProducerName = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setDate(2, releaseDate);
            ps.setString(3, producerName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
            return false;
        }
    }

    public boolean albumHasArtist(String albumTitle, java.sql.Date releaseDate) {
        final String sql = "SELECT 1 FROM RecordedBy WHERE AlbumTitle = ? AND AlbumDate = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, albumTitle);
            ps.setDate(2, releaseDate);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true if at least one linked artist exists
            }
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
            return false;
        }
    }

    public boolean albumHasArtist(String albumTitle, java.sql.Date releaseDate, String artistName, java.sql.Date artistDebut) {
        final String sql = "SELECT 1 FROM RecordedBy WHERE AlbumTitle = ? AND AlbumDate = ? AND ArtistName = ? AND ArtistDebut = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, albumTitle);
            ps.setDate(2, releaseDate);
            ps.setString(3, artistName);
            ps.setDate(4, artistDebut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
            return false;
        }
    }

    public boolean albumHasSong(String albumTitle, java.sql.Date albumDate) {
        final String sql = "SELECT 1 FROM Has WHERE AlbumTitle = ? AND AlbumDate = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, albumTitle);
            ps.setDate(2, albumDate);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true if at least one linked song exists
            }
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
            return false;
        }
    }

    public boolean albumHasSong(String albumTitle, java.sql.Date albumDate, String songTitle, java.sql.Date songRelease) {
        final String sql = "SELECT 1 FROM Has WHERE AlbumTitle = ? AND AlbumDate = ? AND SongTitle = ? AND SongDate = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, albumTitle);
            ps.setDate(2, albumDate);
            ps.setString(3, songTitle);
            ps.setDate(4, songRelease);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
            return false;
        }
    }

    public boolean producerHasAlbum(String name) {
        final String sql = "SELECT 1 FROM ProducedBy WHERE ProducerName = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true if there is at least one linked album
            }
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
            return false; // assume false on error
        }
    }

    public boolean artistHasAlbum(String stageName, java.sql.Date debutDate) {
        final String sql = "SELECT 1 FROM RecordedBy WHERE ArtistName = ? AND ArtistDebut = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, stageName);
            ps.setDate(2, debutDate);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // true if at least one linked artist exists
            }
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
            return false;
        }
    }

    public boolean artistHasSong(String stageName, java.sql.Date artistDebut) {
        final String sql = "SELECT 1 FROM PerformedBy WHERE ArtistName = ? AND ArtistDebut = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, stageName);
            ps.setDate(2, artistDebut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next(); // returns true if the artist is linked to at least one song
            }
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
            return false;
        }
    }

    public boolean artistHasSong(String stageName, java.sql.Date artistDebut, String songTitle, java.sql.Date songRelease) {
        final String sql = "SELECT 1 FROM PerformedBy WHERE ArtistName = ? AND ArtistDebut = ? AND SongTitle = ? AND SongDate = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, stageName);
            ps.setDate(2, artistDebut);
            ps.setString(3, songTitle);
            ps.setDate(4, songRelease);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
            return false;
        }
    }

    public boolean genreHasSong(String genreName) {
        final String sql = "SELECT 1 FROM BelongsTo WHERE GenreName = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, genreName);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
            return false;
        }
    }

    public boolean genreHasSong(String genreName, String songTitle, java.sql.Date songReleaseDate) {
        final String sql = "SELECT 1 FROM BelongsTo WHERE GenreName = ? AND SongTitle = ? AND SongDate = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, genreName);
            ps.setString(2, songTitle);
            ps.setDate(3, songReleaseDate);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            Utils.SqlErrorHandler(e);
            return false;
        }
    }

}

