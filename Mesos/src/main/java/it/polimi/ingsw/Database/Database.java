package it.polimi.ingsw.Database;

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
    private static String DBName="mesosdb";
    private static String HOST="localhost";
    private static String PORT="3306";
    private static final String URL="jdbc:mysql://"+HOST+":"+PORT+"/"+DBName+"?createDatabaseIfNotExist=true";
    private static final String user="root";
    private static final String password="";

    private static final int LEADERBOARD_SIZE=15;

    private Database() {}

    /**
     * Returns the singleton database connection.<p>
     * If the connection has not been initialized yet, it will created by invoke {@link #connect()}.
     * @return the active {@link Connection} to the database
     */
    public static Connection getConnection()
    {
        if(connection==null) connect();

        return connection;
    }

    /**
     * Establishes a connection to the database using the configured connection parameters.
     * If the database doesn't exist yet, it is automatically create by the MySQL driver.
     * The schema is then initialized if the tables aren't present yet.
     * @throws RuntimeException if a database access error occurs
     */
    public static void connect()
    {
        try
        {
            connection=DriverManager.getConnection(URL, user, password);
            initSchema();
        }
        catch(SQLException e)
        {
            throw new RuntimeException(e);
        }
    }

    private static void initSchema()
    {
        try(Statement stmt=connection.createStatement())
        {
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS `game` (" +
                            "`gameID` varchar(32) NOT NULL, " +
                            "`playersNumber` int(11) NOT NULL, " +
                            "PRIMARY KEY (`gameID`))");

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS `player` (" +
                            "`playerID` varchar(32) NOT NULL, " +
                            "`nickname` varchar(64) NOT NULL, " +
                            "PRIMARY KEY (`playerID`))");

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS `scoreboard` (" +
                            "`gameID` varchar(32) NOT NULL REFERENCES `game` (`gameID`) ON UPDATE CASCADE, " +
                            "`playerID` varchar(32) NOT NULL REFERENCES `player` (`playerID`) ON UPDATE CASCADE, " +
                            "`points` int NOT NULL, " +
                            "PRIMARY KEY (`gameID`,`playerID`))");
        }
        catch(SQLException e)
        {
            throw new RuntimeException(e);
        }
    }

    /**
     * Insert a new game into the database.
     * @param gameID the identifier of the game
     * @param playersNumber the number of the player participating in the game
     * @throws RuntimeException if a database access error occurs
     */
    public static void insertNewGame(String gameID, int playersNumber)
    {
        try(PreparedStatement stmt=connection.prepareStatement("INSERT IGNORE INTO game VALUES (?, ?)"))
        {
            stmt.setString(1, gameID);
            stmt.setInt(2, playersNumber);
            System.out.println(stmt);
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
    public static void insertNewPlayer(String playerID, String nickname)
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
    public static void insertPlayerPoints(String gameID, String playerID, int points)
    {
        try(PreparedStatement stmt=connection.prepareStatement("INSERT INTO scoreboard VALUES (?, ?, ?)"))
        {
            stmt.setString(1, gameID);
            stmt.setString(2, playerID);
            stmt.setInt(3, points);
            System.out.println(stmt);
            stmt.executeUpdate();
        }
        catch(SQLException e)
        {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves the leaderboard for game with a specific number of players.<p>
     * The method return up to {@value LEADERBOARD_SIZE} players ranked by total score.
     * Each entry is formatter as {@code "position:nickname:score"}.<p>
     * If the specified player is not in the top {@value LEADERBOARD_SIZE}, their ranking is still included as the last element of the list.
     * @param playerID the identifier of the player to ensure the inclusion in the leaderboard
     * @param playersNumber the number of the players used to filter the games
     * @return a list of leaderboard formatted as {@code "position:nickname:score"}
     * @throws RuntimeException if a database access error occurs
     */
    public static List<String> getLeaderBoard(String playerID, int playersNumber)
    {
        List<String> result=new ArrayList<>();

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

                int playerRank=-1;
                String playerEntry=null;

                while(res.next())
                {
                    String ID=res.getString("playerID");
                    String nickname=res.getString("nickname");
                    int score=res.getInt("score");

                    if(score!=prevScore)
                        rank=position;

                    prevScore=score;

                    String entry=rank+":"+nickname+":"+score;

                    if(position<=LEADERBOARD_SIZE)
                        result.add(entry);

                    if(playerID.equals(ID))
                    {
                        playerRank=rank;
                        playerEntry=entry;
                    }

                    position++;
                }

                if(playerRank>LEADERBOARD_SIZE && playerEntry!=null)
                    result.set(LEADERBOARD_SIZE-1, playerEntry);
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
    public static boolean isPlayerIn(String playerID)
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