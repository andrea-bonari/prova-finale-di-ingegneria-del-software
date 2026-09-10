package it.polimi.ingsw.utils;

import it.polimi.ingsw.dtos.DatabaseDTO;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility class responsible for managing database access and operation.<br>
 * This class provide static methods to:
 * <ul>
 *     <li>Establish and retrieve a database connection</li>
 *     <li>Insert game and player data into the database</li>
 *     <li>Check the existence of players</li>
 *     <li>Retrieve leaderboard information (limited to 15 results)</li>
 * </ul><p>
 * The class follows a singleton-like approach for the database connection,
 * ensuring that only {@link Connection} instance is used throughout the application.<p>
 * If the database is unreachable or unconfigured, every method fails silently:
 * writes are no-ops, reads return empty results, and no exception propagates
 * to the caller. This lets the rest of the application run without a database.
 */
public class Database {
    private static final Logger LOGGER = Logger.getLogger(Database.class.getName());

    private static Connection connection;
    private static boolean unavailable = false;

    private static final String DBName = getEnvOrDefault("DB_NAME", "mesosdb");
    private static final String HOST = getEnvOrDefault("DB_HOST", "localhost");
    private static final String PORT = getEnvOrDefault("DB_PORT", "3306");
    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DBName + "?createDatabaseIfNotExist=true";
    private static final String user = getEnvOrDefault("DB_USER", "root");
    private static final String password = getEnvOrDefault("DB_PASSWORD", "");
    private static Database instance = null;

    private Database() {
    }

    /**
     * Reads a value from the environment, falling back to a default if unset or blank.
     *
     * @param key          the environment variable name
     * @param defaultValue the value to use if the variable is not set
     * @return the environment value, or the default
     */
    private static String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    /**
     * Singleton getter method to either instantiate or forward a reference to the Database instance
     *
     * @return a reference to the DB instance
     */
    public static Database getInstance() {
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }

    /**
     * Returns the singleton database connection, or {@code null} if the database
     * is unreachable. Once a connection attempt fails, subsequent calls will not
     * retry automatically within the same run — see {@link #connect()}.
     *
     * @return the active {@link Connection}, or {@code null} if unavailable
     */
    public synchronized Connection getConnection() {
        if (connection == null && !unavailable)
            instance.connect();

        return connection;
    }

    /**
     * Attempts to establish a connection to the database using the configured
     * connection parameters. If the database doesn't exist yet, it is automatically
     * created by the MySQL driver. The schema is then initialized if the tables
     * aren't present yet.<p>
     * If the connection attempt fails for any reason, the failure is logged and
     * the database is marked unavailable for the remainder of this run; no
     * exception is thrown.
     */
    public synchronized void connect() {
        try {
            connection = DriverManager.getConnection(URL, user, password);

            try (Statement stmt = connection.createStatement()) {
                stmt.execute("SET default_storage_engine=InnoDB");
            }

            initSchema();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Database unavailable, continuing without persistence: " + e.getMessage());
            connection = null;
            unavailable = true;
        }
    }

    /**
     * Initializes the database schema by creating the necessary tables if they do not already exist.
     * Failures here are logged and treated the same as a failed connection.
     */
    private synchronized void initSchema() {
        try (Statement stmt = connection.createStatement()) {
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS `game` (" +
                            "`gameID` varchar(64) NOT NULL, " +
                            "`playersNumber` int(11) NOT NULL, " +
                            "`date` DATE NOT NULL, " +
                            "PRIMARY KEY (`gameID`))");

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS `player` (" +
                            "`playerID` varchar(64) NOT NULL, " +
                            "`nickname` varchar(64) NOT NULL, " +
                            "PRIMARY KEY (`playerID`))");

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS `scoreboard` (" +
                            "`gameID` varchar(64) NOT NULL, " +
                            "`playerID` varchar(64) NOT NULL, " +
                            "`points` int NOT NULL, " +
                            "PRIMARY KEY (`gameID`,`playerID`), " +
                            "FOREIGN KEY (`gameID`) REFERENCES `game`(`gameID`) ON UPDATE CASCADE ON DELETE NO ACTION, " +
                            "FOREIGN KEY (`playerID`) REFERENCES `player`(`playerID`) ON UPDATE CASCADE ON DELETE NO ACTION)");
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to initialize database schema, continuing without persistence: " + e.getMessage());
            connection = null;
            unavailable = true;
        }
    }

    /**
     * Insert a new game into the database. Does nothing if the database is unavailable.
     *
     * @param gameID        the identifier of the game
     * @param playersNumber the number of the player participating in the game
     */
    public synchronized void insertNewGame(String gameID, int playersNumber) {
        Connection conn = getConnection();
        if (conn == null) return;

        try (PreparedStatement stmt = conn.prepareStatement("INSERT IGNORE INTO game (gameID, playersNumber, date) VALUES (?, ?, ?)")) {
            stmt.setString(1, gameID);
            stmt.setInt(2, playersNumber);
            stmt.setDate(3, new java.sql.Date(System.currentTimeMillis()));
            stmt.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to insert game, skipping: " + e.getMessage());
        }
    }

    /**
     * Insert a new player into the database. Does nothing if the database is unavailable.
     *
     * @param playerID the identifier of the player
     * @param nickname the nickname of the player
     */
    public synchronized void insertNewPlayer(String playerID, String nickname) {
        Connection conn = getConnection();
        if (conn == null) return;

        try (PreparedStatement stmt = conn.prepareStatement("INSERT IGNORE INTO player VALUES (?, ?)")) {
            stmt.setString(1, playerID);
            stmt.setString(2, nickname);
            stmt.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to insert player, skipping: " + e.getMessage());
        }
    }

    /**
     * Insert the final score of a player for a specific game into the database.
     * Does nothing if the database is unavailable.
     *
     * @param gameID   the identifier of the game
     * @param playerID the identifier of the player
     * @param points   the score achieved by the player in the game
     */
    public synchronized void insertPlayerPoints(String gameID, String playerID, int points) {
        Connection conn = getConnection();
        if (conn == null) return;

        try (PreparedStatement stmt = conn.prepareStatement("INSERT INTO scoreboard VALUES (?, ?, ?)")) {
            stmt.setString(1, gameID);
            stmt.setString(2, playerID);
            stmt.setInt(3, points);
            stmt.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to insert player points, skipping: " + e.getMessage());
        }
    }

    /**
     * Retrieves the leaderboard for games with a specific number of players.<p>
     * The method returns players ranked by total score.<p>
     * Returns an empty list if the database is unavailable or the query fails.
     *
     * @param playersNumber the number of the players used to filter the games
     * @return a list of leaderboard entries, or an empty list if unavailable
     */
    public synchronized List<DatabaseDTO.DatabaseEntryDTO> getLeaderBoard(int playersNumber) {
        List<DatabaseDTO.DatabaseEntryDTO> result = new ArrayList<>();

        Connection conn = getConnection();
        if (conn == null) return result;

        String query = "SELECT player.playerID, nickname, SUM(points) as score " +
                "FROM game " +
                "JOIN scoreboard ON scoreboard.gameID=game.gameID " +
                "JOIN player ON scoreboard.playerID=player.playerID " +
                "WHERE playersNumber=? " +
                "GROUP BY player.playerID, nickname " +
                "ORDER BY score DESC";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, playersNumber);

            try (ResultSet res = stmt.executeQuery()) {
                int position = 1;
                int rank = 0;
                int prevScore = -1;

                while (res.next()) {
                    String nickname = res.getString("nickname");
                    int score = res.getInt("score");

                    if (score != prevScore)
                        rank = position;

                    prevScore = score;

                    result.add(new DatabaseDTO.DatabaseEntryDTO(rank, nickname, score));

                    position++;
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to fetch leaderboard, returning empty: " + e.getMessage());
        }

        return result;
    }

    /**
     * Checks whether a player exists in the database.
     * Returns {@code false} if the database is unavailable.
     *
     * @param playerID the identifier of the player
     * @return {@code True} if player exists in the database, {@code False} otherwise or if unavailable
     */
    public synchronized boolean isPlayerIn(String playerID) {
        Connection conn = getConnection();
        if (conn == null) return false;

        try (PreparedStatement stmt = conn.prepareStatement("SELECT 1 FROM player WHERE playerID=?")) {
            stmt.setString(1, playerID);

            try (ResultSet res = stmt.executeQuery()) {
                return res.next();
            }
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to check player existence, returning false: " + e.getMessage());
            return false;
        }
    }
}