package it.polimi.ingsw.Utils;

import it.polimi.ingsw.DTOs.DatabaseDTO;
import it.polimi.ingsw.Exceptions.DatabaseConnectionFailureException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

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
 * ensuring that only {@link Connection} instance is used throughout the application.
 */
public class Database
{
    private static Connection connection;
    private static final String DBName="mesosdb";
    private static final String HOST="localhost";
    private static final String PORT="3306";
    private static final String URL="jdbc:mysql://"+HOST+":"+PORT+"/"+DBName+"?createDatabaseIfNotExist=true";
    private static final String user="root";
    private static final String password="";
    private static Database instance = null;

    private Database() {}

    /**
     * Singleton getter method to either instantiate or forward a reference to the Database instance
     * @return a reference to the DB instance
     */
    public static Database getInstance()
    {
        if(instance==null)
        {
            instance = new Database();
        }
        return instance;
    }

    /**
     * Returns the singleton database connection.<p>
     * If the connection has not been initialized yet, it will created by invoke {@link #connect()}.
     * @return the active {@link Connection} to the database
     */
    public synchronized Connection getConnection() throws SQLException
	{
        if(connection==null)
            instance.connect();

        return connection;
    }

    /**
     * Establishes a connection to the database using the configured connection parameters.
     * If the database doesn't exist yet, it is automatically create by the MySQL driver.
     * The schema is then initialized if the tables aren't present yet.
     * @throws DatabaseConnectionFailureException if a database access error occurs
     */
    public synchronized void connect() throws SQLException
	{
        try
        {
            connection=DriverManager.getConnection(URL, user, password);

			try(Statement stmt=connection.createStatement())
			{
				stmt.execute("SET default_storage_engine=InnoDB");
			}

            initSchema();
        }
        catch(SQLException e)
        {
            throw new DatabaseConnectionFailureException("Failed to connect to the database: "+e.getMessage());
        }
    }

    /**
     * Initializes the database schema by creating the necessary tables if they do not already exist.
     */
    private synchronized void initSchema()
    {
        try(Statement stmt=connection.createStatement())
        {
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
        }
        catch(SQLException e)
        {
            throw new DatabaseConnectionFailureException("Failed to initialized database schema.");
        }
    }

    /**
     * Insert a new game into the database.
     * @param gameID the identifier of the game
     * @param playersNumber the number of the player participating in the game
     * @throws RuntimeException if a database access error occurs
     */
    public synchronized void insertNewGame(String gameID, int playersNumber)
    {
        try(PreparedStatement stmt=connection.prepareStatement("INSERT IGNORE INTO game (gameID, playersNumber, date) VALUES (?, ?, ?)"))
        {
            stmt.setString(1, gameID);
            stmt.setInt(2, playersNumber);
            stmt.setDate(3, new java.sql.Date(System.currentTimeMillis()));
            stmt.executeUpdate();
        }
        catch(SQLException e)
        {
            throw new RuntimeException(e);
        }
    }

    /**
     * Insert a new player into the database.
     * @param playerID the identifier of the player
     * @param nickname the nickname of the player
     * @throws RuntimeException if a database access error occurs
     */
    public synchronized void insertNewPlayer(String playerID, String nickname)
    {
        try(PreparedStatement stmt=connection.prepareStatement("INSERT IGNORE INTO player VALUES (?, ?)"))
        {

            stmt.setString(1, playerID);
            stmt.setString(2, nickname);
            stmt.executeUpdate();
        }
        catch(SQLException e)
        {
            throw new RuntimeException(e);
        }
    }

    /**
     * Insert the final score of a player for a specific game into the database.
     * @param gameID the identifier of the game
     * @param playerID the identifier of the player
     * @param points the score achieved by the player in the game
     * @throws RuntimeException if a database access error occurs
     */
    public synchronized void insertPlayerPoints(String gameID, String playerID, int points)
    {
        try(PreparedStatement stmt=connection.prepareStatement("INSERT INTO scoreboard VALUES (?, ?, ?)"))
        {
            stmt.setString(1, gameID);
            stmt.setString(2, playerID);
            stmt.setInt(3, points);
            stmt.executeUpdate();
        }
        catch(SQLException e)
        {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves the leaderboard for game with a specific number of players.<p>
     * The method returns players ranked by total score.
     * Each entry is formatter as {@code "position:nickname:score"}.<p>
     * @param playersNumber the number of the players used to filter the games
     * @return a list of leaderboard formatted as {@code "position:nickname:score"}
     * @throws RuntimeException if a database access error occurs
     */
    public synchronized List<DatabaseDTO.DatabaseEntryDTO> getLeaderBoard(int playersNumber)
    {
        List<DatabaseDTO.DatabaseEntryDTO> result=new ArrayList<>();

        String query="SELECT player.playerID, nickname, SUM(points) as score " +
                "FROM game " +
                "JOIN scoreboard ON scoreboard.gameID=game.gameID " +
                "JOIN player ON scoreboard.playerID=player.playerID " +
                "WHERE playersNumber=? " +
                "GROUP BY player.playerID, nickname " +
                "ORDER BY score DESC";

        try(PreparedStatement stmt=connection.prepareStatement(query))
        {
            stmt.setInt(1, playersNumber);

            try(ResultSet res=stmt.executeQuery())
            {
                int position=1;
                int rank=0;
                int prevScore=-1;

                while(res.next())
                {
                    String nickname=res.getString("nickname");
                    int score=res.getInt("score");

                    if(score!=prevScore)
                        rank=position;

                    prevScore=score;

                    result.add(new DatabaseDTO.DatabaseEntryDTO(rank, nickname, score));

                    position++;
                }
            }
        }
        catch(SQLException e)
        {
            throw new RuntimeException(e.getMessage());
        }

        return result;
    }

    /**
     * Checks whether a player exists in the database.
     * @param playerID the identifier of the player
     * @return {@code True} if player exist in the database, {@code False} otherwise
     * @throws RuntimeException if a database access error occurs
     */
    public synchronized boolean isPlayerIn(String playerID)
    {
        try(PreparedStatement stmt=connection.prepareStatement("SELECT 1 FROM player WHERE playerID=?"))
        {
            stmt.setString(1, playerID);

            try(ResultSet res=stmt.executeQuery())
            {
                return res.next();
            }
        }
        catch(SQLException e)
        {
            throw new RuntimeException(e);
        }
    }
}