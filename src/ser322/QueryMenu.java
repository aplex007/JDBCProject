package ser322;

import java.sql.*;
import java.util.Scanner;

public class QueryMenu {
    private final Connection conn;
    private final Scanner in;

    public QueryMenu(Connection conn, Scanner in) {
        this.conn = conn;
        this.in = in;
    }

    public void show() {
        while (true) {
            System.out.println("-- Prebuilt Queries --");
            System.out.println("1) List all artists");
            System.out.println("2) List all albums");
            System.out.println("3) Songs by artist");
            System.out.println("4) Album tracklist");
            System.out.println("5) Songs in genre");
            System.out.println("6) Song count per artist");
            System.out.println("7) Albums by producer");
            System.out.println("0) Back");
            System.out.print("Choose: ");
            String c = in.nextLine().trim();
            System.out.println();

            switch (c) {
                case "1" -> listAllArtists();
                case "2" -> listAllAlbums();
                case "3" -> songsByArtist();
                case "4" -> albumTracklist();
                case "5" -> songsInGenre();
                case "6" -> songCountPerArtist();
                case "7" -> albumsByProducer();
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void listAllArtists() {
        final String sql = "SELECT StageName, DebutDate, RealName FROM Artist ORDER BY StageName";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.printf("%-25s %-12s %-25s%n", "StageName", "DebutDate", "RealName");
            System.out.println("--------------------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-25s %-12s %-25s%n",
                        rs.getString("StageName"),
                        rs.getDate("DebutDate"),
                        rs.getString("RealName"));
            }
            System.out.println();
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void listAllAlbums() {
        final String sql = "SELECT Title, ReleaseDate FROM Album ORDER BY Title";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.printf("%-35s %-12s%n", "Title", "ReleaseDate");
            System.out.println("--------------------------------------------------");
            while (rs.next()) {
                System.out.printf("%-35s %-12s%n",
                        rs.getString("Title"),
                        rs.getDate("ReleaseDate"));
            }
            System.out.println();
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void songsByArtist() {
        System.out.print("Enter Artist name: ");
        String name = in.nextLine().trim();
        final String sql = """
            SELECT S.Title AS SongTitle, A.StageName AS ArtistName
            FROM Song S
            JOIN PerformedBy PB ON PB.SongTitle = S.Title AND PB.SongDate = S.ReleaseDate
            JOIN Artist A ON A.StageName = PB.ArtistName AND A.DebutDate = PB.ArtistDebut
            WHERE A.StageName = ?""";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println();
                System.out.printf("%-30s %-12s%n", "Title", "StageName");
                System.out.println("--------------------------------------------------");
                while (rs.next()) {
                    System.out.printf("%-30s %-20s%n",
                            rs.getString("SongTitle"),
                            rs.getString("ArtistName"));
                }
            }
            System.out.println();
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void albumTracklist() {
        System.out.print("Enter Album title: ");
        String title = in.nextLine().trim();
        final String sql = """
            SELECT S.Title AS SongTitle, H.TrackNumber
            FROM Has H
            JOIN Song S ON S.Title = H.SongTitle AND S.ReleaseDate = H.SongDate
            WHERE H.AlbumTitle = ?
            ORDER BY H.TrackNumber""";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println();
                while (rs.next()) {
                    System.out.printf("Track %d: %s%n",
                            rs.getInt("TrackNumber"),
                            rs.getString("SongTitle"));
                }
            }
            System.out.println();
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void songsInGenre() {
        System.out.print("Enter Genre: ");
        String genre = in.nextLine().trim();
        final String sql = """
            SELECT S.Title, S.ReleaseDate
            FROM BelongsTo B
            JOIN Song S ON S.Title = B.SongTitle AND S.ReleaseDate = B.SongDate
            WHERE B.GenreName = ?""";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, genre);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println();
                System.out.printf("%-30s %-12s%n", "Title", "ReleaseDate");
                System.out.println("--------------------------------------------------");
                while (rs.next()) {
                    System.out.printf("%-30s %-12s%n",
                            rs.getString("Title"),
                            rs.getDate("ReleaseDate"));
                }
            }
            System.out.println();
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void songCountPerArtist() {
        final String sql = """
            SELECT ArtistName, COUNT(*) AS SongCount
            FROM PerformedBy
            GROUP BY ArtistName
            ORDER BY SongCount DESC""";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.printf("%-25s %s%n", "ArtistName", "SongCount");
            System.out.println("-------------------------------------");
            while (rs.next()) {
                System.out.printf("%-25s %d%n",
                        rs.getString("ArtistName"),
                        rs.getInt("SongCount"));
            }
            System.out.println();
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }

    private void albumsByProducer() {
        System.out.print("Enter Producer name: ");
        String name = in.nextLine().trim();
        final String sql = """
            SELECT AL.Title AS AlbumTitle, AL.ReleaseDate AS AlbumReleaseDate
            FROM Album AL
            JOIN ProducedBy PB ON AL.Title = PB.AlbumTitle AND AL.ReleaseDate = PB.AlbumDate
            JOIN Producer P ON P.Name = PB.ProducerName
            WHERE P.Name = ?
            ORDER BY AL.Title""";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println();
                System.out.printf("%-30s %-12s%n", "Title", "ReleaseDate");
                System.out.println("--------------------------------------------------");
                while (rs.next()) {
                    System.out.printf("%-30s %-12s%n",
                            rs.getString("AlbumTitle"),
                            rs.getDate("AlbumReleaseDate"));
                }
            }
            System.out.println();
        } catch (SQLException e) {
            System.err.println("SQL attempted: " + sql);
            Utils.SqlErrorHandler(e);
        }
    }
}
