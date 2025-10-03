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
                case "1" -> System.out.println("Need to implement.");
                case "2" -> System.out.println("Need to implement.");
                case "3" -> System.out.println("Need to implement.");
                case "4" -> System.out.println("Need to implement.");
                case "5" -> System.out.println("Need to implement.");
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }
}
