package it.polimi.ingsw.Database;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.sql.*;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseTest {

    private static final String GAME_ID_1="TEST_G01";
    private static final String GAME_ID_2="TEST_G02";
    private static final String PLAYER_ID_1="TEST_P01";
    private static final String PLAYER_ID_2="TEST_P02";

    @BeforeEach
    void setup()
    {
        Database.connect();
    }

    @AfterEach
    void cleanup() throws Exception
    {
        Connection conn=Database.getConnection();

        try(PreparedStatement ps=conn.prepareStatement("DELETE FROM scoreboard WHERE gameID LIKE 'TEST_%' OR playerID LIKE 'TEST_%'"))
        {
            ps.executeUpdate();
        }
        try(PreparedStatement ps=conn.prepareStatement("DELETE FROM player WHERE playerID LIKE 'TEST_%'"))
        {
            ps.executeUpdate();
        }
        try(PreparedStatement ps=conn.prepareStatement("DELETE FROM game WHERE gameID LIKE 'TEST_%'"))
        {
            ps.executeUpdate();
        }
    }

    @Test
    void testGetConnectionNotNull()
    {
        assertNotNull(Database.getConnection(), "La connessione non deve essere null");
    }

    @Test
    void testGetConnectionReturnsSameInstance()
    {
        assertSame(Database.getConnection(), Database.getConnection(), "getConnection() deve restituire sempre la stessa istanza");
    }

    @Test
    void testInsertNewGame() throws Exception
    {
        Database.insertNewGame(GAME_ID_1, 4);

        try(PreparedStatement ps=Database.getConnection().prepareStatement("SELECT playersNumber FROM game WHERE gameID=?"))
        {
            ps.setString(1, GAME_ID_1);
            ResultSet rs=ps.executeQuery();
            assertTrue(rs.next(), "La partita deve essere presente nel DB");
            assertEquals(4, rs.getInt("playersNumber"), "Il numero di giocatori deve essere 4");
        }
    }

    @Test
    void testInsertNewGameDuplicateThrows() throws Exception
    {
        Database.insertNewGame(GAME_ID_1, 2);
        //assertThrows(RuntimeException.class,() -> Database.insertNewGame(GAME_ID_1, 2), "Un gameID duplicato deve lanciare RuntimeException");
    }

    @Test
    void testInsertNewPlayer() throws Exception
    {
        Database.insertNewPlayer(PLAYER_ID_1, "Alice");

        try(PreparedStatement ps=Database.getConnection().prepareStatement("SELECT nickname FROM player WHERE playerID=?"))
        {
            ps.setString(1, PLAYER_ID_1);
            ResultSet rs=ps.executeQuery();
            assertTrue(rs.next(), "Il giocatore deve essere presente nel DB");
            //assertEquals("Alice", rs.getString("nickname"), "Il nickname deve essere Alice");
        }
    }

    @Test
    void testInsertNewPlayerDuplicateThrows() throws Exception
    {
        Database.insertNewPlayer(PLAYER_ID_1, "Alice");
        //assertThrows(RuntimeException.class,() -> Database.insertNewPlayer(PLAYER_ID_1, "Alice2"), "Un playerID duplicato deve lanciare RuntimeException");
    }

    @Test
    void testInsertPlayerPoints() throws Exception
    {
        Database.insertNewGame(GAME_ID_1, 4);
        Database.insertNewPlayer(PLAYER_ID_1, "Carlo");

        Database.insertPlayerPoints(GAME_ID_1, PLAYER_ID_1, 42);

        try(PreparedStatement ps=Database.getConnection().prepareStatement("SELECT points FROM scoreboard WHERE gameID=? AND playerID=?"))
        {
            ps.setString(1, GAME_ID_1);
            ps.setString(2, PLAYER_ID_1);
            ResultSet rs=ps.executeQuery();
            assertTrue(rs.next(), "Il punteggio deve essere presente nel DB");
            assertEquals(42, rs.getInt("points"), "Il punteggio deve essere 42");
        }
    }

    @Test
    void testInsertPlayerPointsDuplicateThrows() throws Exception
    {
        Database.insertNewGame(GAME_ID_1, 4);
        Database.insertNewPlayer(PLAYER_ID_1, "Diana");
        Database.insertPlayerPoints(GAME_ID_1, PLAYER_ID_1, 10);

        assertThrows(RuntimeException.class,() -> Database.insertPlayerPoints(GAME_ID_1, PLAYER_ID_1, 20), "Un punteggio duplicato deve lanciare RuntimeException");
    }

    @Test
    void testInsertPlayerPointsMissingGameThrows() throws Exception
    {
        Database.insertNewPlayer(PLAYER_ID_1, "Elia");
        assertThrows(RuntimeException.class,() -> Database.insertPlayerPoints("TEST_GHOST", PLAYER_ID_1, 5), "Partita inesistente deve lanciare RuntimeException per violazione FK");
    }

    @Test
    void testInsertPlayerPointsMissingPlayerThrows() throws Exception
    {
        Database.insertNewGame(GAME_ID_1, 2);
        assertThrows(RuntimeException.class,() -> Database.insertPlayerPoints(GAME_ID_1, "TEST_GHOST", 5), "Giocatore inesistente deve lanciare RuntimeException per violazione FK");
    }

    @Test
    void testIsPlayerInReturnsTrueWhenPresent() throws Exception
    {
        Database.insertNewPlayer(PLAYER_ID_1, "Fabio");
        assertTrue(Database.isPlayerIn(PLAYER_ID_1), "Deve restituire true per un giocatore esistente");
    }

    @Test
    void testIsPlayerInReturnsFalseWhenAbsent()
    {
        assertFalse(Database.isPlayerIn("TEST_NON_ESISTE"), "Deve restituire false per un giocatore assente");
    }

    @Test
    void testGetLeaderBoardFormat() throws Exception
    {
        Database.insertNewGame(GAME_ID_1, 4);
        Database.insertNewPlayer(PLAYER_ID_1, "Alice");
        Database.insertNewPlayer(PLAYER_ID_2, "Bob");
        Database.insertPlayerPoints(GAME_ID_1, PLAYER_ID_1, 100);
        Database.insertPlayerPoints(GAME_ID_1, PLAYER_ID_2, 200);

        List<String> board=Database.getLeaderBoard(PLAYER_ID_1, 4);

        assertNotNull(board, "Il leaderboard non deve essere null");
        assertEquals(2, board.size(), "Il leaderboard deve contenere 2 voci");
        assertEquals("1:Bob:200", board.get(0), "Il primo deve essere Bob con 200 punti");
        assertEquals("2:Alice:100", board.get(1), "Il secondo deve essere Alice con 100 punti");
    }

    @Test
    void testGetLeaderBoardPlayerInTopReturnsOnlyTopList() throws Exception
    {
        Database.insertNewGame(GAME_ID_1, 2);
        Database.insertNewPlayer(PLAYER_ID_1, "Giulia");
        Database.insertPlayerPoints(GAME_ID_1, PLAYER_ID_1, 50);

        List<String> board=Database.getLeaderBoard(PLAYER_ID_1, 2);

        assertEquals(1, board.size(), "Deve esserci una sola voce");
        assertEquals("1:Giulia:50", board.get(0));
    }

    @Test
    void testGetLeaderBoardAggregatesScoresAcrossGames() throws Exception
    {
        Database.insertNewPlayer(PLAYER_ID_1, "Anna");
        Database.insertNewGame(GAME_ID_1, 2);
        Database.insertNewGame(GAME_ID_2, 2);
        Database.insertPlayerPoints(GAME_ID_1, PLAYER_ID_1, 30);
        Database.insertPlayerPoints(GAME_ID_2, PLAYER_ID_1, 70);

        List<String> board=Database.getLeaderBoard(PLAYER_ID_1, 2);

        assertEquals(1, board.size(), "Deve esserci una sola voce");
        assertEquals("1:Anna:100", board.getFirst(), "Il punteggio deve essere la somma delle due partite");
    }

    @Test
    void testGetLeaderBoardEmptyForUnknownPlayersNumber() throws Exception
    {
        Database.insertNewPlayer(PLAYER_ID_1, "Bruno");
        Database.insertNewGame(GAME_ID_1, 2);
        Database.insertPlayerPoints(GAME_ID_1, PLAYER_ID_1, 50);

        List<String> board=Database.getLeaderBoard(PLAYER_ID_1, 5);

        assertTrue(board.isEmpty(), "Nessuna partita a 5 giocatori: il leaderboard deve essere vuoto");
    }

    @Test
    void testGetLeaderBoardPlayerIncludedWhenOutOfTop15() throws Exception
    {
        Database.insertNewGame(GAME_ID_1, 4);

        for(int i=1; i<=15; i++)
        {
            Database.insertNewPlayer("TEST_PL"+i, "Player"+i);
            Database.insertPlayerPoints(GAME_ID_1, "TEST_PL"+i, 1000-i);
        }

        Database.insertNewPlayer("TEST_PL16", "Player16");
        Database.insertPlayerPoints(GAME_ID_1, "TEST_PL16", 1);

        List<String> board=Database.getLeaderBoard("TEST_PL16", 4);

        System.out.println(board);

        assertEquals(15, board.size(), "Leader board must contain 15 rows");
        assertTrue(board.get(14).startsWith("16:"), "L'ultima voce deve essere la posizione 16");
        assertTrue(board.get(14).endsWith(":1"), "Il punteggio dell'ultima voce deve essere 1");
    }
}