/**
 * RelationshipMenu manages the relationship tables
 * in the MusicStreamCLI database application.
 *
 * This menu allows users to create, view, and delete associations
 * between core entities, reflecting how they connect in the music
 * streaming domain.
 */

package ser322;

import java.sql.Connection;
import java.util.Scanner;

public class RelationshipMenu {
    private final Connection conn;
    private final Scanner in;

    public RelationshipMenu(Connection conn, Scanner in) {
        this.conn = conn;
        this.in = in;
    }

    public void show() {
        while (true) {
            System.out.println("-- Relationships --");
            System.out.println("1) ProducedBy");
            System.out.println("2) RecordedBy");
            System.out.println("3) PerformedBy");
            System.out.println("4) Has (album tracks)");
            System.out.println("5) BelongsTo (song genres)");
            System.out.println("0) Back");
            System.out.print("Choose: ");
            String c = in.nextLine().trim();
            System.out.println();
            switch (c) {
                case "1", "2", "3", "4", "5" -> System.out.println("Need to implement.");
                case "0" -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // need to implement
}
