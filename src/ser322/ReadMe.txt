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
