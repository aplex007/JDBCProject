/**
 * MusicStreamCLI is a simple CLI UI that utilizes SQL to access the Music Stream Database.
 * Once connected using CMD, users can view, insert, update, and delete entries as well as run general preloaded queries.
 * This program assumes the schema and initial sample data already exists.
 * ------------------------------------------------------------
 *
 * Error handling:
 * - Args echo with masked password
 * - Clear usage block and user-friendly message prints
 * - SQL error handler with hints + SQLState
 *
 * Build (Windows CMD):
 * :: Set the JDBC driver JAR for this session (choose one)
 * * If the JAR is in your project's lib folder
 * set "JAR=%CD%\lib\mysql-connector-j-9.2.0.jar"
 * Or an absolute path:
 * set "JAR=C:\full\path\to\mysql-connector-j-9.2.0.jar"
 *
 * if not exist out mkdir out
 * javac -cp ".;%JAR%" -d out "src\ser322\MusicStreamCLI.java"
 *
 * Run (Windows CMD) — Option A: WITHOUT default schema (set it in-app via Utilities → Use schema)
 * java -cp "out;%JAR%" ^
 * ser322.MusicStreamCLI ^
 * jdbc:mysql://localhost:3306/ ^
 * <DB_USER> ^
 * "<DB_PASSWORD>" ^
 * com.mysql.cj.jdbc.Driver
 *
 * Run (Windows CMD) — Option B: WITH default schema (space URL-encoded)
 * java -cp "out;%JAR%" ^
 * ser322.MusicStreamCLI ^
 * jdbc:mysql://localhost:3306/Music%20Stream ^
 * <DB_USER> ^
 * "<DB_PASSWORD>" ^
 * com.mysql.cj.jdbc.Driver
 *
 * Build + Run (one-liner, with default schema):
 * set "JAR=%CD%\lib\mysql-connector-j-9.2.0.jar" & ^
 * if not exist out mkdir out & ^
 * javac -cp ".;%JAR%" -d out "src\ser322\MusicStreamCLI.java" & ^
 * java -cp "out;%JAR%" ser322.MusicStreamCLI jdbc:mysql://localhost:3306/Music%20Stream <DB_USER> "<DB_PASSWORD>" com.mysql.cj.jdbc.Driver
 *
 * Examples:
 * :: Without schema (set in Utilities → Use schema → "Music Stream")
 * java -cp "out;lib\mysql-connector-j-9.2.0.jar" ser322.MusicStreamCLI jdbc:mysql://localhost:3306/ root "p@ss*word" com.mysql.cj.jdbc.Driver
 *
 * :: With schema in URL (note the %20 for space)
 * java -cp "out;lib\mysql-connector-j-9.2.0.jar" ser322.MusicStreamCLI jdbc:mysql://localhost:3306/Music%20Stream root "p@ss*word" com.mysql.cj.jdbc.Driver
 *
 * Notes:
 *  - The schema name contains a space ("Music Stream"). Either:
 *      a) URL-encode the space (Music%20Stream) in the JDBC URL, or
 *      b) Use fully-qualified, backticked names: `Music Stream`.`Artist`.
 *  - This CLI keeps the connection open and returns to the main menu
 *    after each action until user chooses to Exit.
 *
 */

 List of Individual Contributions by Team Member

 Shazeb Mallick

- Implemented new relationship management functionality within the RelationshipMenu class file:
  - BelongsTo-related functions: addBelongsTo(), linkBelongsTo(), listBelongsTo(), deleteBelongsTo()
  - Album and Artist relationship checks: albumHasProducer(), albumHasArtist(), albumHasSong()
  - Producer and Genre relationship checks: producerHasAlbum(), artistHasAlbum(), artistHasSong(), genreHasSong()
  - Linking functions: linkHas(), linkPerformedBy(), linkRecordedBy(), linkProducedBy()

- Implemented new song management functionality within the SongMenu class file:
  - Menu control: show() (displays the submenu for songs)
  - Core CRUD operations: addSong(), editSong(), listSong(), deleteSong()
  - Utility and search features: searchSongs(), songExists()

- Implemented new album management functionality within the AlbumMenu class file:
  - Menu control: show() (displays the submenu for albums)
  - Core CRUD operations: addAlbum(), editAlbum(), listAlbum(), searchAlbum(), deleteAlbum()
  - Utility and validation: albumExists()
  - Extended addAlbum() functionality to include linking options for related entities (Song, Producer, and Artist)

- Implemented and enhanced artist management functionality within the ArtistMenu class file:
  - Updated addArtist() to include linking functionality for connecting artists to related entities (Album and Song)
  - Utility and validation: artistExists()

- Implemented new producer management functionality within the ProducerMenu class file:
  - Menu control: show() (displays the submenu for producers)
  - Core CRUD operations: addProducer(), editProducer(), listProducers(), searchProducers(), deleteProducer()
  - Utility and validation: producerExists()
  - Extended addProducer() functionality to include linking options for the related Album entity

- Updated the MusicStream CLI class file:
  - Main method: refactored to remove redundant code and improve clarity

- Updated the QueryMenu class file:
  - Standardized header output formatting across multiple query functions: AlbumsByProducer(), SongsAndGenre(),
    AlbumTrackList(), and SongsByArtist()

- Tested all functions and menu options in each class file to ensure correct operation:
  - RelationshipMenu, QueryMenu, UtilityMenu, SongMenu, MusicStreamCLI, AlbumMenu, ArtistMenu, GenreMenu, and ProducerMenu

- Documented individual contributions in ReadMe.txt file

Ben Kelleher

-Implemented initial MusicStreamCLI class and (Connection conn):
  -main() method takes in user args and establishes database connection.
  -CLI UI menu: loop()  Keep menu running until exit.

-Implemented initial Menus and Submenus for entities and relationships:
  -artistsMenu()  artist submenu with user selection options.
  -albumsMenu()  albums submenu with user selection options.
  -songsMenu()  songs submenu with user selection options.
  -producersMenu () producers submenu with user selection options.
  -genresMenu() genre submenu with user selection options.
  -relationshipsMenu() relationships submenu with user selection options.
  -queriesMenu() queries submenu with user selection options.
  -utilitiesMenu() utilities submenu with user selection options.

-Implemented SQL methods for add, edit, list, search, and delete for the following:
  -addArtist() : INSERT Artist row. User prompts for each section and option to quit during entry.
  -editArtist(): UPDATE Artist row by PK. User prompts for each section and option to quit during entry.
  -listArtists(): SELECT all artists to list and print for user.
  -searchArtists(): Artists search for using StageName, RealName, or Date. (partial text contains for names).
  -deleteArtists(): DELETE Artist by composite PK. Clear prompts + list affordance.
  -addAlbum(): INSERT Album row. User prompts for each section and option to quit during entry.
  -editAlbum(): UPDATE Album by PK (Title + ReleaseDate)
  -listAlbums(): SELECT and show all albums
  -searchAlbums(): Search albums by Title or ReleaseDate
  -deleteAlbums(): DELETE Album by composite PK. Clear prompts + list affordance.
  -addSong(): INSERT Song row. Primary composite key: Title + ReleaseDate. Optional: SongWriter, Duration.
  -editSong(): UPDATE Song row by composite PK,
  -listSongs(): SELECT and show all songs
  -searchSongs(): Search songs by Title, ReleaseDate, or both.
  -deleteSong(): DELETE Song by composite PK. Clear prompts + list affordance.
  -addProducer(): INSERT Producer row.
  -editProducer(): UPDATE Producer row by PK (Name)
  -listProducers(): SELECT and show all producers
  -searchProducers(): Search producers by name.
  -deleteProducer(): DELETE Producer by PK. Clear prompt + list affordance.

-Implemented Diagnostics menu selections.
  -dbConnCheck(): Check current Database connection.
  -showSchema(): Show the current schema for the jdbc connection.
  -useSchema(): Change the current schema for the jdbc connection.
  -listTables(): List the tables available in the current schema with the connection.
  -info(): Display driver and database info.

-Implemented SqlErrorHandler
  -User-friendly sql error explanation method. Prints error message as needed and gives hint to fix.

-Implemented user Input help methods.
  -isCancel(): Cancel or back out during entry.
  -readLineOrCancel(): If user cancels during entry return null.
  -readNonEmptyOrCancel(): Allow cancel for non-empty.
  -readDateOrCancel(): Allow cancel for date input issue.
  -readIntOrCancel(): Allow cancel for integer input issue.
  -confirmProceed(): Allow user to confirm entries.
  -printReview(): Print a review of entries for user for confirmation.
  -Implemented QuickView list helpers: Give user option to show lists sql operation methods.
  -listAlbumsQuickView(): QuickView albums (Title + ReleaseDate).
  -listArtistsQuickView(): QuickView artists (StageName + DebutDate).
  -listSongsQuickView(): QuickView songs (Title + ReleaseDate).
  -listProducersQuickView(): QuickView producers (Name).
  -listGenresQuickView(): QuickView genres (Name).

-Implemented the following RelationshipMenu methods:
  -producedByMenu(): ProducedBy submenu (Add/List/Delete).
  -addProducedBy(): Insert row into ProducedBy.
  -listProducedBy(): List all ProducedBy rows.
  -deleteProducedBy(): Delete ProducedBy row by (composite key).
  -recordedByMenu(): RecordedBy submenu (Add/List/Delete).
  -addRecordedBy() { //Insert row into RecordedBy.
  -listRecordedBy(): List all RecordedBy rows.
  -deleteRecordedBy(): Delete by composite key.

-Tested CLI UI numerous times for menu selection, data insert, edit, delete, and list methods.

-Refactored all delete methods to fix unwanted exit when user hit enter without data entry.

Julie De La Rosa

    -Set up and managed GitHub repository

    -Restructured the project into modular class files
        -Separated the original monolithic MusicStreamCLI the team was originally working on
         and organized into class files: MusicStreamCLI, ArtistMenu, AlbumMenu, SongMenu, ProducerMenu,
         GenreMenu, RelationshipMenu, QueryMenu, UtilityMenu and Utils
        -Updated constructors, imports, and menu calls to ensure compatibility across all classes
        -Verified that each menu compiled and functioned independently while maintaining shared utility access

    -Implemented full functionality for the GenreMenu class file
        -Created and tested CRUD and search operations
        -Implemented the following methods:
           -addGenre(): INSERT Genre row. User prompts for name entry and option to cancel during input.
           -editGenre(): UPDATE Genre row by PK. Includes validation, null handling, and cancel option.
           -listGenres(): SELECT all genres to list and print for user with formatted output.
           -searchGenres(): Genre search using LIKE operator with list affordance and clear results display.
           -deleteGenre(): DELETE Genre by PK. Includes list preview, confirmation prompt, and SQL validation.

    -Finalized and refined the QueryMenu class
        -Integrated prebuilt queries including:
            -listAllAlbums()
            -songsByArtist()
            -albumTrackList()
            -songsInGenre()
            -songCountPerArtist()
            -albumsByProducer()

        -General refactoring and quality improvements
            -Reviewed and corrected method references across menus (Utils helpers, constructors, SqlErrorHandler calls).

        -Tested final integrated system
            -Verified functionality across all entity menus and prebuilt queries.
            -Ensured all CRUD, search, and relationship operations performed correctly post-refactor.