package it.polimi.ingsw.database;

import it.polimi.ingsw.dtos.DatabaseDTO;
import it.polimi.ingsw.utils.Database;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DatabaseTest {

    private static final String GAME_ID_1 = "TEST_G01";
    private static final String GAME_ID_2 = "TEST_G02";
    private static final String PLAYER_ID_1 = "TEST_P01";
    private static final String PLAYER_ID_2 = "TEST_P02";
    private static final Database db = Database.getInstance();


    /**
     * Setup necessary to establish a connection with a DB service and setting up the tables cleaning them
     *
     * @throws Exception Exception thrown by the DB
     */
    @BeforeEach
    void setup() throws Exception {
        db.connect();

        Connection conn = db.getConnection();

        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM scoreboard WHERE gameID LIKE '%' OR playerID LIKE '%'")) {
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM player WHERE playerID LIKE '%'")) {
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM game WHERE gameID LIKE '%'")) {
            ps.executeUpdate();
        }
    }

    /**
     * Cleanup of the tables necessary for determinism's sake of the other tests
     *
     * @throws Exception Exception thrown by the DB
     */
    @AfterEach
    void cleanup() throws Exception {
        Connection conn = db.getConnection();

        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM scoreboard WHERE gameID LIKE '%' OR playerID LIKE '%'")) {
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM player WHERE playerID LIKE '%'")) {
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM game WHERE gameID LIKE '%'")) {
            ps.executeUpdate();
        }
    }

    /**
     * Test DB Connection
     *
     * @throws SQLException Exception thrown by the DB
     */
    @Test
    void testGetConnectionNotNull() throws SQLException {
        assertNotNull(db.getConnection(), "La connessione non deve essere null");
    }

    /**
     * Test getting multiple connections returns the same instance
     *
     * @throws SQLException Exception thrown by the DB
     */
    @Test
    void testGetConnectionReturnsSameInstance() throws SQLException {
        assertSame(db.getConnection(), db.getConnection(), "getConnection() deve restituire sempre la stessa istanza");
    }


    /**
     * Tests Inserting a new game in the DB
     *
     * @throws Exception Exception thrown by the DB
     */
    @Test
    void testInsertNewGame() throws Exception {
        db.insertNewGame(GAME_ID_1, 4);

        try (PreparedStatement ps = db.getConnection().prepareStatement("SELECT playersNumber FROM game WHERE gameID=?")) {
            ps.setString(1, GAME_ID_1);
            ResultSet rs = ps.executeQuery();
            assertTrue(rs.next(), "La partita deve essere presente nel DB");
            assertEquals(4, rs.getInt("playersNumber"), "Il numero di giocatori deve essere 4");
        }
    }


    /**
     * Tests the insertion of a new player
     *
     * @throws Exception Exception thrown by the DB
     */
    @Test
    void testInsertNewPlayer() throws Exception {
        db.insertNewPlayer(PLAYER_ID_1, "Alice");

        try (PreparedStatement ps = db.getConnection().prepareStatement("SELECT nickname FROM player WHERE playerID=?")) {
            ps.setString(1, PLAYER_ID_1);
            ResultSet rs = ps.executeQuery();
            assertTrue(rs.next(), "Il giocatore deve essere presente nel DB");
            //assertEquals("Alice", rs.getString("nickname"), "Il nickname deve essere Alice");
        }
    }

    /**
     * Tests inserting player points to a player
     *
     * @throws Exception Exception thrown by the DB
     */
    @Test
    void testInsertPlayerPoints() throws Exception {
        db.insertNewGame(GAME_ID_1, 4);
        db.insertNewPlayer(PLAYER_ID_1, "Carlo");

        db.insertPlayerPoints(GAME_ID_1, PLAYER_ID_1, 42);

        try (PreparedStatement ps = db.getConnection().prepareStatement("SELECT points FROM scoreboard WHERE gameID=? AND playerID=?")) {
            ps.setString(1, GAME_ID_1);
            ps.setString(2, PLAYER_ID_1);
            ResultSet rs = ps.executeQuery();
            assertTrue(rs.next(), "Il punteggio deve essere presente nel DB");
            assertEquals(42, rs.getInt("points"), "Il punteggio deve essere 42");
        }
    }

    /**
     * Tests that the insertion of a duplicate player throws an exception
     *
     * @throws Exception Exception thrown by the DB
     */
    @Test
    void testInsertPlayerPointsDuplicateThrows() throws Exception {
        db.insertNewGame(GAME_ID_1, 4);
        db.insertNewPlayer(PLAYER_ID_1, "Diana");
        db.insertPlayerPoints(GAME_ID_1, PLAYER_ID_1, 10);

        assertThrows(RuntimeException.class, () -> db.insertPlayerPoints(GAME_ID_1, PLAYER_ID_1, 20), "Un punteggio duplicato deve lanciare RuntimeException");
    }


    /**
     * Tests trying to insert a player without a game related throws an exception
     *
     * @throws Exception Exception thrown by the DB
     */
    @Test
    void testInsertPlayerPointsMissingGameThrows() throws Exception {
        db.insertNewPlayer(PLAYER_ID_1, "Elia");
        assertThrows(RuntimeException.class, () -> db.insertPlayerPoints("TEST_GHOST", PLAYER_ID_1, 5), "Partita inesistente deve lanciare RuntimeException per violazione FK");
    }


    /**
     * Tests trying to insert points to an inexistent player throws an exception
     *
     * @throws Exception Exception thrown by the DB
     */
    @Test
    void testInsertPlayerPointsMissingPlayerThrows() throws Exception {
        db.insertNewGame(GAME_ID_1, 2);
        assertThrows(RuntimeException.class, () -> db.insertPlayerPoints(GAME_ID_1, "TEST_GHOST", 5), "Giocatore inesistente deve lanciare RuntimeException per violazione FK");
    }

    /**
     * Test player returns true if present in the DB
     *
     * @throws Exception Exception thrown by the DB
     */
    @Test
    void testIsPlayerInReturnsTrueWhenPresent() throws Exception {
        db.insertNewPlayer(PLAYER_ID_1, "Fabio");
        assertTrue(db.isPlayerIn(PLAYER_ID_1), "Deve restituire true per un giocatore esistente");
    }

    /**
     * Tests that player returns false if not present in the DB
     *
     * @throws Exception Exception thrown by the DB
     */
    @Test
    void testIsPlayerInReturnsFalseWhenAbsent() throws Exception {
        assertFalse(db.isPlayerIn("TEST_NON_ESISTE"), "Deve restituire false per un giocatore assente");
    }

    /**
     * Tests getting the leaderboard format
     *
     * @throws Exception Exception thrown by the DB
     */
    @Test
    void testGetLeaderBoardFormat() throws Exception {
        db.insertNewGame(GAME_ID_1, 4);
        db.insertNewPlayer(PLAYER_ID_1, "Alice");
        db.insertNewPlayer(PLAYER_ID_2, "Bob");
        db.insertPlayerPoints(GAME_ID_1, PLAYER_ID_1, 100);
        db.insertPlayerPoints(GAME_ID_1, PLAYER_ID_2, 200);

        List<DatabaseDTO.DatabaseEntryDTO> board = db.getLeaderBoard(4);

        assertNotNull(board, "Il leaderboard non deve essere null");
        assertEquals(2, board.size(), "Il leaderboard deve contenere 2 voci");
        assertEquals(new DatabaseDTO.DatabaseEntryDTO(1, "Bob", 200), board.get(0), "Il primo deve essere Bob con 200 punti");
        assertEquals(new DatabaseDTO.DatabaseEntryDTO(2, "Alice", 100), board.get(1), "Il secondo deve essere Alice con 100 punti");
    }

    /**
     * Tests getting a player in top leaderboard returns only the top list
     *
     * @throws Exception
     */
    @Test
    void testGetLeaderBoardPlayerInTopReturnsOnlyTopList() throws Exception {
        db.insertNewGame(GAME_ID_1, 2);
        db.insertNewPlayer(PLAYER_ID_1, "Giulia");
        db.insertPlayerPoints(GAME_ID_1, PLAYER_ID_1, 50);

        List<DatabaseDTO.DatabaseEntryDTO> board = db.getLeaderBoard(2);

        assertEquals(1, board.size(), "Deve esserci una sola voce");
        assertEquals(new DatabaseDTO.DatabaseEntryDTO(1, "Giulia", 50), board.getFirst());
    }


    /**
     * Tests that the scores of the leaderboard actually aggregates all the scores across the games
     *
     * @throws Exception Exception thrown by the DB
     */
    @Test
    void testGetLeaderBoardAggregatesScoresAcrossGames() throws Exception {
        db.insertNewPlayer(PLAYER_ID_1, "Anna");
        db.insertNewGame(GAME_ID_1, 2);
        db.insertNewGame(GAME_ID_2, 2);
        db.insertPlayerPoints(GAME_ID_1, PLAYER_ID_1, 30);
        db.insertPlayerPoints(GAME_ID_2, PLAYER_ID_1, 70);

        List<DatabaseDTO.DatabaseEntryDTO> board = db.getLeaderBoard(2);

        assertEquals(1, board.size(), "Deve esserci una sola voce");
        assertEquals(new DatabaseDTO.DatabaseEntryDTO(1, "Anna", 100), board.getFirst(), "Il punteggio deve essere la somma delle due partite");
    }

    /**
     * Tests getting a leaderboard returns an empty result for an unknown number of players
     *
     * @throws Exception Exception thrown by the DB
     */
    @Test
    void testGetLeaderBoardEmptyForUnknownPlayersNumber() throws Exception {
        db.insertNewPlayer(PLAYER_ID_1, "Bruno");
        db.insertNewGame(GAME_ID_1, 2);
        db.insertPlayerPoints(GAME_ID_1, PLAYER_ID_1, 50);

        List<DatabaseDTO.DatabaseEntryDTO> board = db.getLeaderBoard(5);
        System.out.println(board);

        assertTrue(board.isEmpty(), "Nessuna partita a 5 giocatori: il leaderboard deve essere vuoto");
    }
}