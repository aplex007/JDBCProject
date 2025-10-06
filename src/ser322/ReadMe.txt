/**
 * MusicStreamCLI is a simple CLI UI that utilizes SQL to access the Music Stream Database.
 */


//Steps for Creating the Database//

1. Open MySQL Workbench (tested with version 8.0.43 CE, Build 532.4808, 64-bit, Community Edition)
   - Launch MySQL Workbench and connect to your MySQL server.

2. Create a new schema and associated tables
   - Execute the following SQL to create the database schema and its tables:

   CREATE SCHEMA `Music Stream`;

   CREATE TABLE `Music Stream` . `Artist` (
       StageName VARCHAR(100) NOT NULL,
       DebutDate DATE NOT NULL,
       RealName VARCHAR(100),
       PRIMARY KEY (StageName, DebutDate)
   );

   CREATE TABLE `Music Stream`. `Producer` (
       Name VARCHAR(100) NOT NULL,
       PRIMARY KEY (Name)
   );

   CREATE TABLE `Music Stream`. `Album` (
       Title VARCHAR(255) NOT NULL,
       ReleaseDate DATE NOT NULL,
       PRIMARY KEY (Title, ReleaseDate)
   );

   CREATE TABLE `Music Stream`. `Genre` (
       Name VARCHAR(50) NOT NULL,
       PRIMARY KEY (Name)
   );

   CREATE TABLE `Music Stream`. `Song` (
       Title VARCHAR(255) NOT NULL,
       ReleaseDate DATE NOT NULL,
       Songwriter VARCHAR(100),
       Duration TIME,
       PRIMARY KEY (Title, ReleaseDate)
   );


   CREATE TABLE `Music Stream`. `ProducedBy` (
       AlbumTitle VARCHAR(255) NOT NULL,
       AlbumDate DATE  NOT NULL,
       ProducerName VARCHAR(100) NOT NULL,
       PRIMARY KEY (AlbumTitle, AlbumDate, ProducerName),
       FOREIGN KEY (AlbumTitle, AlbumDate)
           REFERENCES Album(Title, ReleaseDate)
           ON UPDATE CASCADE
           ON DELETE CASCADE,
       FOREIGN KEY (ProducerName)
           REFERENCES Producer(Name)
           ON UPDATE CASCADE
           ON DELETE CASCADE
   );

   CREATE TABLE `Music Stream`. `RecordedBy` (
       AlbumTitle VARCHAR(255) NOT NULL,
       AlbumDate DATE NOT NULL,
       ArtistName VARCHAR(100) NOT NULL,
       ArtistDebut DATE NOT NULL,
       PRIMARY KEY (AlbumTitle, AlbumDate, ArtistName, ArtistDebut),
       FOREIGN KEY (AlbumTitle, AlbumDate)
           REFERENCES Album(Title, ReleaseDate)
           ON UPDATE CASCADE
           ON DELETE CASCADE,
       FOREIGN KEY (ArtistName, ArtistDebut)
           REFERENCES Artist(StageName, DebutDate)
           ON UPDATE CASCADE
           ON DELETE CASCADE
   );

   CREATE TABLE `Music Stream`.`PerformedBy` (
       SongTitle VARCHAR(255) NOT NULL,
       SongDate DATE NOT NULL,
       ArtistName VARCHAR(100) NOT NULL,
       ArtistDebut DATE NOT NULL,
       PRIMARY KEY (SongTitle, SongDate, ArtistName, ArtistDebut),
       FOREIGN KEY (SongTitle, SongDate)
           REFERENCES Song(Title, ReleaseDate)
           ON UPDATE CASCADE
           ON DELETE CASCADE,
       FOREIGN KEY (ArtistName, ArtistDebut)
           REFERENCES Artist(StageName, DebutDate)
           ON UPDATE CASCADE
           ON DELETE CASCADE
   );

   CREATE TABLE `Music Stream`.`Has` (
       AlbumTitle VARCHAR(255) NOT NULL,
       AlbumDate DATE NOT NULL,
       SongTitle VARCHAR(255) NOT NULL,
       SongDate DATE NOT NULL,
       TrackNumber INT NOT NULL,
       PRIMARY KEY (AlbumTitle, AlbumDate, SongTitle, SongDate),
       FOREIGN KEY (AlbumTitle, AlbumDate)
           REFERENCES Album(Title, ReleaseDate)
           ON UPDATE CASCADE
           ON DELETE CASCADE,
       FOREIGN KEY (SongTitle, SongDate)
           REFERENCES Song(Title, ReleaseDate)
           ON UPDATE CASCADE
           ON DELETE CASCADE
   );


   CREATE TABLE `Music Stream`.`BelongsTo` (
       SongTitle VARCHAR(255) NOT NULL,
       SongDate DATE NOT NULL,
       GenreName VARCHAR(50) NOT NULL,
       PRIMARY KEY (SongTitle, SongDate, GenreName),
       FOREIGN KEY (SongTitle, SongDate)
           REFERENCES Song(Title, ReleaseDate)
           ON UPDATE CASCADE
           ON DELETE CASCADE,
       FOREIGN KEY (GenreName)
           REFERENCES Genre(Name)
           ON UPDATE CASCADE
           ON DELETE CASCADE
   );


3. Insert data for all tables
   - Execute the following SQL scripts to populate tables:


   USE `Music Stream`;

   -- Insert Artists
   INSERT INTO `Artist` (`StageName`, `DebutDate`, `RealName`)
   VALUES
   ('Queen', '1970-07-27', 'Freddie Mercury'),
   ('Adele', '2006-01-01', 'Adele Adkins'),
   ('Led Zeppelin', '1968-09-01', 'Robert Plant');


   -- Insert Producers
   INSERT INTO `Producer` (`Name`)
   VALUES
   ('Roy Thomas Baker'),
   ('Rick Rubin'),
   ('Jimmy Page');

   -- Insert Albums
   INSERT INTO `Album` (`Title`, `ReleaseDate`)
   VALUES
   ('A Night at the Opera', '1975-11-21'),
   ('21', '2011-01-24'),
   ('Led Zeppelin IV', '1971-11-08');


   -- Insert Genres
   INSERT INTO `Genre` (`Name`)
   VALUES
   ('Rock'),
   ('Pop'),
   ('Blues');

   -- Insert Songs
   INSERT INTO `Song` (`Title`, `ReleaseDate`, `Songwriter`, `Duration`)
   VALUES
   ('Bohemian Rhapsody', '1975-10-31', 'Freddie Mercury', '00:05:55'),
   ('Someone Like You', '2011-01-24', 'Adele Adkins', '00:04:47'),
   ('Stairway to Heaven', '1971-11-08', 'Robert Plant', '00:08:02');

   -- Insert relationships for ProducedBy
   INSERT INTO `ProducedBy` (`AlbumTitle`, `AlbumDate`, `ProducerName`)
   VALUES
   ('A Night at the Opera', '1975-11-21', 'Roy Thomas Baker'),
   ('21', '2011-01-24', 'Rick Rubin'),
   ('Led Zeppelin IV', '1971-11-08', 'Jimmy Page');


   -- Insert relationships for RecordedBy
   INSERT INTO `RecordedBy` (`AlbumTitle`, `AlbumDate`, `ArtistName`, `ArtistDebut`)
   VALUES
   ('A Night at the Opera', '1975-11-21', 'Queen', '1970-07-27'),
   ('21', '2011-01-24', 'Adele', '2006-01-01'),
   ('Led Zeppelin IV', '1971-11-08', 'Led Zeppelin', '1968-09-01');

   -- Insert relationships for PerformedBy
   INSERT INTO `PerformedBy` (`SongTitle`, `SongDate`, `ArtistName`, `ArtistDebut`)
   VALUES
   ('Bohemian Rhapsody', '1975-10-31', 'Queen', '1970-07-27'),
   ('Someone Like You', '2011-01-24', 'Adele', '2006-01-01'),
   ('Stairway to Heaven', '1971-11-08', 'Led Zeppelin', '1968-09-01');


   -- Insert relationships for Has
   INSERT INTO `Has` (`AlbumTitle`, `AlbumDate`, `SongTitle`, `SongDate`, `TrackNumber`)
   VALUES
   ('A Night at the Opera', '1975-11-21', 'Bohemian Rhapsody', '1975-10-31', 11),
   ('21', '2011-01-24', 'Someone Like You', '2011-01-24', 11),
   ('Led Zeppelin IV', '1971-11-08', 'Stairway to Heaven', '1971-11-08', 4);


   -- Insert relationships for BelongsTo
   INSERT INTO `BelongsTo` (`SongTitle`, `SongDate`, `GenreName`)
   VALUES
   ('Bohemian Rhapsody', '1975-10-31', 'Rock'),
   ('Someone Like You', '2011-01-24', 'Pop'),
   ('Stairway to Heaven', '1971-11-08', 'Rock'),
   ('Stairway to Heaven', '1971-11-08', 'Blues');



// Runtime Environment Requirements //

1. **Java Development Kit (JDK)**
   - Tested with OpenJDK 25 (should work with JDK 21 or newer).
   - Ensure JAVA_HOME is set and added to your PATH.

2. **JDBC Driver**
   - `mysql-connector-j-9.2.0.jar` is required.
   - Ensure this JAR is included in your classpath when compiling/running.

3. **MySQL Workbench**
   - Tested with version 8.0.43 CE (Build 532.4808, 64-bit, Community Edition).

4. **MySQL Server**
   - Local MySQL server required (tested with MySQL 8.x).
   - Connection URL: `jdbc:mysql://localhost:3306/Music%20Stream`
   - Example credentials: `user=root`, `password=yourpassword`

5. **Operating System**
   - Tested on Windows 11 64-bit.

6. **Additional Notes**
   - Ensure the MySQL server is running locally before starting the application.
   - All scripts, including CREATE TABLE and INSERT statements, should be executed in
     the Music Stream schema before running the Java program.
   - The JDBC driver must be available at runtime for successful database connection.



// Steps for Executing (compile/run) Application //

/**
 * Once connected using CMD, users can view, insert, update, and delete entries as well as run general preloaded queries.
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

Program Structure
-----------------
- UI Layer:
  Command-line interface (MusicStreamCLI) that provides menus and submenus for user interaction.
  Each menu (ArtistMenu, AlbumMenu, SongMenu, etc.) manages entity-specific CRUD operations.

- Middle Layer:
  Utility classes (Utils, RelationshipMenu, QueryMenu, UtilityMenu) handle shared logic such as
  input validation, confirmation prompts, formatted display, and reusable SQL relationship linking.

- Database Layer:
  MySQL relational schema `Music Stream` with normalized tables: Artist, Album, Song, Producer,
  Genre, and relationship tables (ProducedBy, RecordedBy, PerformedBy, Has, BelongsTo).

- JDBC Connectivity:
  Managed through a single persistent `Connection` instance created in `MusicStreamCLI.main()`,
  passed to each menu class for prepared statements and transactions.


  src/
   └── ser322/
       ├── MusicStreamCLI.java        Main program entry point
       ├── ArtistMenu.java            Manages Artist entity (CRUD)
       ├── AlbumMenu.java             Manages Album entity (CRUD)
       ├── SongMenu.java              Manages Song entity (CRUD)
       ├── ProducerMenu.java          Manages Producer entity (CRUD)
       ├── GenreMenu.java             Manages Genre entity (CRUD)
       ├── RelationshipMenu.java      Manages linking tables (ProducedBy, RecordedBy, etc.)
       ├── QueryMenu.java             Prebuilt queries
       ├── UtilityMenu.java           Schema utilities
       └── Utils.java                 Shared helper methods



 // Project Presentation Video URL //
 -----------------------------
 https://youtu.be/_Yy7qxldKrA
-----------------------------


 // List of Individual Contributions by Team Member and Deliverable //

----------------
 Shazeb Mallick
----------------

-- Deliverable 4 --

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
  - Enhanced the QueryMenu class file by adding looping functionality that allows users to view existing entries
    in the Genre table before selecting a genre to edit.

- Added looping logic to all add functions across entity menus to ensure users are repeatedly prompted for valid
  input when choosing to link the current entity with related entities.

- Tested all functions and menu options in each class file to ensure correct operation:
  - RelationshipMenu, QueryMenu, UtilityMenu, SongMenu, MusicStreamCLI, AlbumMenu, ArtistMenu, GenreMenu, and ProducerMenu

- Documented my individual contributions for the entire project in ReadMe.txt file

- Documented Joseph Jernigan's individual contributions for the entire project in the ReadMe.txt file

- Edited and formatted the README.txt file, specifically the “Individual Contributions” section, to improve aesthetic
  readability; designed and implemented clear subsection dividers to distinguish contributions from each group member.

- For the project presentation video, demonstrated the update and delete functionality in the Java application,
  and highlighted each team member’s individual contributions based on their README.txt entries.

- Implemented the detailed steps for creating the database in the README.txt file, including specifying the required
  MySQL Workbench version, creating the schema and tables, and inserting initial data into the database.

- Researched and specified the software and system requirements for running the project, including :
  - Java JDK version (tested with OpenJDK 25)
  - JDBC driver (mysql-connector-j-9.2.0.jar)
  - MySQL Workbench version 8.0.43
  - MySQL Server version
  - Operating system (tested on Windows 11 64-bit)
  - Additional notes to ensure the application runs smoothly.


-- Deliverable 3 --

- Generated the SQL script files from the group Google Doc document
  - CREATE, INSERT, and SELECT scripts that defined, populated, and retrieved data from the database.

- Updated the CREATE TABLE scripts by refining attribute names and data types,
  and revising primary and foreign key definitions with accurate references for all entities and relationships.
  - Entities: Artist, Producer, Album, Genre, Song
  - Relationships: ProducedBy, RecordedBy, PerformedBy, Has, BelongsTo

- Updated the INSERT scripts by revising and verifying the initial data for accuracy across all
  entities and relationships. Ensured consistent and aesthetic formatting throughout the scripts to improve readability
  and organization of the inserted data.

- Reviewed and tested all SELECT scripts to ensure they executed correctly and produced the
  expected output. Additionally, implemented several custom queries, including:
  - Select all artists and their debut dates
  - Select all albums and their release dates
  - List all songs on a particular album (including track numbers)
  - List all songs in a specific genre
  - Count the number of songs each artist performed

- Tested all SQL script files in MySQL Workbench to verify correct functionality and output:
  - CREATE TABLE scripts: ensured all tables were created successfully with the proper structure and constraints.
  - INSERT scripts: confirmed that all data was inserted accurately into the appropriate tables.
  - SELECT scripts: validated that each query returned the expected results and accurate output.

- Shared and managed the Google Docs collaboration link to allow all team members to access, edit, and contribute to
  the SQL script documents in real time.

- Updated the relational model by revising and completing attribute tables for several entities and relationships.
  - Added and filled in attributes for the ProducedBy, RecordedBy, PerformedBy, Has, and BelongsTo relations.
  - Identified and underlined the primary key attributes for each relation to ensure clarity and proper database
    design representation.

- Enhanced the relational model by adding foreign key references for the Producer, Album, Artist, Song,
  and Genre entities, as well as for the ProducedBy, RecordedBy, and PerformedBy relations to visually
  represent all key relationships within the database structure.

- Improved the relational model formatting for readability by spacing tables and attributes neatly and
  arranging arrows clearly, making it easier to identify which foreign key references point to their
  corresponding parent table attributes.


-- Deliverable 2 --

- Created the ER model in Lucidchart and shared the collaboration file with group members, allowing everyone
  to contribute and edit the diagram.

- Updated the ER model by adding necessary relationships, and entitity and relationship attributes
  - RecordedBy relationship diamond
  - Songwriter attribute to the Song entity
  - TrackNumber attribute to the Has relationship linking Song and Album

- Updated the ER model by adding and adjusting participation constraints and orthogonality for
  all entities and relationships. Specifically:
   - PerformedBy (Song ↔ Artist)
   - BelongsTo (Song ↔ Genre)
   - Has (Song ↔ Album)
   - RecordedBy (Artist ↔ Album)
   - ProducedBy (Producer ↔ Album)

- Adjusted the layout of the ER diagram to improve readability and aesthetics, ensuring that all entities,
  attributes, and relationships were clearly visible and spaced out to minimize confusion.


-- Deliverable 1 --

- Created the Google Doc for project requirements, including the description, application domain, and project title,
  and sent collaboration invites to team members to allow for joint editing and contribution.

- Drafted the initial project framework, including :
  - Initial requirements
  - Application description
  - Application domain
  - Candidate project titles

- Defined some of the attribute requirements for key entities: Song, Album, Genre, and Artist.

- Defined the relationships between key entities, including:
  - Song ↔ Artist
  - Song ↔ Album
  - Song ↔ Genre
  - Artist ↔ Song
  - Artist ↔ Album
  - Album ↔ Song
  - Genre ↔ Song

- Updated entity attributes:
  - Song: added the SongWriter attribute
  - Producer: added the Name attribute

- Updated relationship constraints:
  - Adjusted orthogonality for the Song–Album relationship
  - Updated participation for Song in Album to include the TrackNumber attribute

- Removed unnecessary candidate key:
  - Deleted the SongID attribute from the Song entity since the group decided to use Title and ReleaseDate
    as the primary key instead of a numeric identifier

--------------
 Ben Kelleher
--------------

-- Deliverable 4 --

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

-- Deliverable 3 --
  -Helped compose and create Relational model diagram.
  -Helped with SQL code for sections of the Create Table, Insert, and Select methods.
  -Tested the Create, Insert, and Select methods and made adjustments as needed.
  -Finalized and submitted the files for grading.

-- Deliverable 2 --
  -Helped compose and structure E-R Diagram.
  -Finalized and submitted the file for grading.

-- Deliverable 1 --
  -Helped compose and type project proposal document.
  -Suggested ideas around design and entities.
  -Finalized and submitted the file for grading.

-------------------
 Julie De La Rosa
-------------------

-- Deliverable 4 --

    -Communicated Deliverable requirements with team
    -Set up and managed GitHub repository
    -Facilitated dividing up the video presentation
    -Gathered and edited final video presentation
    -Contributed to ReadMe.txt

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

-- Deliverable 3 --

    -Communicated Deliverable requirements with team
    -Collaborated with the team on LucidChart
        -Filled in initial relational diagram tuples
    -Reviewed and extensively tested the team's scripts and queries
    -Fixed minor typos


-- Deliverable 2 --

    -Communicated Deliverable requirements with team
    -Collaborated with the team on LucidChart
        -Added entity attributes to ER Diagram

-- Deliverable 1 --

    -Communicated Deliverable requirements with team
    -Suggested music streaming service as the groups chosen database and facilitated vote on the application name.
    -Contributed to putting together the Project Proposal




------------------
 Joseph Jernigan
------------------

-- Deliverable 3 --

- Created initial SQL scripts document:
  - Prepared the Google Doc containing the CREATE TABLE, INSERT, and SELECT scripts for the project.
  - Shared the document with all group members via email invites to enable collaboration and editing.

- Implemented the initial CREATE TABLE scripts:
  - Wrote the initial table creation scripts detailing NOT NULL restrictions and ON UPDATE/ON DELETE constraints.

- Implemented the initial INSERT scripts:
  - Wrote the initial data for all entities and relationships, preparing the import statements.

- Implemented the initial SELECT scripts:
  - Wrote the initial query ideas and implemented the SELECT statements for retrieving data.


-- Deliverable 1 --

- Proposed a design idea for the Song entity: suggested using a numeric SongID as the primary key.




Developed by:
Group 4 – SER 322, Fall 2025
Arizona State University
