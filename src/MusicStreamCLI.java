/**
 * SER322 - Group 4 - Deliverable 4 - CLI UI menu and submenu setup
 * @authors Julie De La Rosa, Shazeb Mallick, Ben Kelleher, Joseph Jernigan
 * @version 1.1 Oct. 1, 2025
 *
 *
 */

package ser322;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Scanner;

public class MusicStreamCLI {
    private final Connection conn;
    private final Scanner in;

    public MusicStreamCLI(Connection conn) {
        this.conn = conn;
        this.in = new Scanner(System.in);
    }

    public static void main(String[] args) {
        int n = args.length;

        for (int i = 0; i < args.length; i++) {
            String shown = (i == 2) ? "****" : args[i];
            System.out.println(String.format("args[%d]: %s", i, shown));
        }
        System.out.println();

        if (n < 4) {
            System.err.println("Not enough arguments: expected 4, but received " + n + ".");
            System.err.println("Provide: <url> <user> <password> <driver>");
            System.err.println();
            System.err.println("Example:");
            System.err.println(" java -cp \"out;<jar>\" ser322.MusicStreamCLI jdbc:mysql://localhost:3306/Music%20Stream root \"p@ss*word\" com.mysql.cj.jdbc.Driver");
            System.err.println("Try: wrap passwords containing special characters (e.g., *) in quotes.");
            System.exit(2);
        }

        final String url = args[0];
        final String user = args[1];
        final String password = args[2];
        final String driver = args[3];

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            System.err.println("Driver not found: " + driver);
            System.exit(3);
            return;
        }

        Connection conn = null;
        try {
            conn = DriverManager.getConnection(url, user, password);
            System.out.println("Connected to database:" + url + " successfully");
            System.out.println();

            conn.setAutoCommit(true);
            conn = DriverManager.getConnection(url, user, password);
            System.out.println("Connected to database:" + url + " successfully");

            conn.setAutoCommit(true);

// 👇 make sure this is here
            conn.setCatalog("Music Stream");


            new MusicStreamCLI(conn).loop();

            System.out.println("Connection closing...");
        } catch (SQLException e) {
            System.err.println("Failed to connect with the provided URL/user/password.");
            Utils.SqlErrorHandler(e);
            System.exit(5);
        } finally {
            if (conn != null) {
                try { conn.close(); System.out.println("Connection closed."); }
                catch (SQLException ce) { System.err.println("Failed to close connection: " + ce.getMessage()); }
            }
        }
    }

    private void loop() {
        while (true) {
            System.out.println("==== Music Stream App ====");
            System.out.println("1) Artists");
            System.out.println("2) Albums");
            System.out.println("3) Songs");
            System.out.println("4) Producers");
            System.out.println("5) Genres");
            System.out.println("6) Relationships");
            System.out.println("7) Prebuilt queries");
            System.out.println("8) Utilities");
            System.out.println("0) Exit");
            System.out.print("Choose: ");

            String c = in.nextLine().trim();
            System.out.println();

            switch (c) {
                case "1" -> new ArtistMenu(conn, in).show();
                case "2" -> new AlbumMenu(conn, in).show();
                case "3" -> new SongMenu(conn, in).show();
                case "4" -> new ProducerMenu(conn, in).show();
                case "5" -> new GenreMenu(conn, in).show();
                case "6" -> new RelationshipMenu(conn, in).show();
                case "7" -> new QueryMenu(conn, in).show();
                case "8" -> new UtilityMenu(conn, in).show();
                case "0" -> { System.out.println("Goodbye!"); return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}
