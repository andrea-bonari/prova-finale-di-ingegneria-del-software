package it.polimi.ingsw.controller;

import it.polimi.ingsw.dtos.DTOMapper;
import it.polimi.ingsw.dtos.GameDTO;
import it.polimi.ingsw.dtos.LeaderBoardDTO;
import it.polimi.ingsw.dtos.OfferCardDTO;
import it.polimi.ingsw.events.*;
import it.polimi.ingsw.events.handlers.GameEventBroker;
import it.polimi.ingsw.events.handlers.GameFSM;
import it.polimi.ingsw.exceptions.*;
import it.polimi.ingsw.model.cards.BuildingCard;
import it.polimi.ingsw.model.cards.Card;
import it.polimi.ingsw.model.cards.OfferCard;
import it.polimi.ingsw.model.cards.TurnOrderCard;
import it.polimi.ingsw.model.Game;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.utils.Database;
import it.polimi.ingsw.utils.InputValidator;
import it.polimi.ingsw.utils.states.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Mediates all interaction between the View/Network layer and the Game model.
 * Is the single entry-point of every player action.
 */
public class Controller {
    private static final int MIN_PLAYERS = 2;
    private static final int MAX_PLAYERS = 5;

    private int maxPlayers = MAX_PLAYERS;
    private final Game game;
    private GameFSM gameFSM;
    private final GameEventBroker gameEventBroker;

    private final List<Player> reconnectedPlayer = new ArrayList<>();

    private List<Player> turnOrder = new ArrayList<>();

    /**
     * Class Constructor
     *
     * @param game            The game model to control
     * @param gameEventBroker The event broker used to publish game events to the FSM.
     */
    public Controller(Game game, GameEventBroker gameEventBroker) {
        this.game = game;
        this.gameEventBroker = gameEventBroker;
    }

    /**
     * Set the finite-state machine used to manage game phases.
     *
     * @param gameFSM the game FSD
     */
    public void setGameFSM(GameFSM gameFSM) {
        this.gameFSM = gameFSM;
    }

    //------------------GAME TRANSITION------------------

    /**
     * Initialise the board and distributes starting resources and start the game.
     *
     * @throws InvalidGameStateException   if the game isn't in {@link SetupState}
     * @throws NotEnoughPlayersException   if no players have been added
     * @throws InvalidPlayerCountException if the player count is outside [2, 5]
     */
    public void startGame() {
        validateState(SetupState.class);

        if (game.getPlayers().isEmpty())
            throw new NotEnoughPlayersException("Need players to start the game");

        if (!canStartGame())
            throw new InvalidPlayerCountException("Player number must be between 2 and " + maxPlayers);

        game.start();
        turnOrder = new ArrayList<>(game.getTotemOrder());
        gameEventBroker.publish(new PlaceTotemEvent("Controller"));
    }

    /**
     * Advances the game to the next round.<p>
     * Resolve events, discard non-building lower-row cards, refills the board.
     *
     * @throws InvalidGameStateException if the game isn't in PLAYING state
     */
    public void nextRound() {
        validateState(SolveEventsState.class);
        turnOrder.clear();
        game.nextRound();

        if (game.getCurrentRound() > Game.MAX_ROUND)
            gameEventBroker.publish(new EndGameEvent("Controller"));
        else {
            turnOrder = new ArrayList<>(game.getTotemOrder());
            gameEventBroker.publish(new PlaceTotemEvent("Controller"));
        }
    }

    /**
     * Ends the game: resolve all remaining events and calculates final score.
     *
     * @throws InvalidGameStateException if the game isn't in {@link SolveEventsState}
     */
    public void endGame() {
        validateState(EndGameState.class);
        game.end();
        gameEventBroker.publish(new EndGameEvent("Controller"));
    }

    /**
     * Checks whether the game has already started.
     *
     * @return {@code true} if the game is no longer in the lobby state, {@code false} otherwise
     */
    public boolean hasGameStarted() {
        return !gameFSM.getCurrentState().getClass().equals(WaitingForPlayersState.class);
    }

    //------------------OPERATION WITH PLAYER------------------

    /**
     * Sets the maximum number of players allowed in the game.
     *
     * @param maxPlayers the maximum number of player
     * @throws InvalidPlayerCountException if the value is outside the range [2, 5]
     */
    public void setMaxPlayers(int maxPlayers) throws InvalidPlayerCountException {
        if (maxPlayers < MIN_PLAYERS || maxPlayers > MAX_PLAYERS) {
            throw new InvalidPlayerCountException("Max players must be between " + MIN_PLAYERS + " and " + MAX_PLAYERS);
        }

        this.maxPlayers = maxPlayers;
    }

    /**
     * Returns the maximum number of player allowed in the game.
     *
     * @return the configured player limit
     */
    public int getMaxPlayers() {
        return maxPlayers;
    }

    /**
     * Returns the current number of registered players.
     *
     * @return the number of players currently in the game (both connected and not)
     */
    public int getPlayerCount() {
        return game.getPlayers().size();
    }

    /**
     * Registers a new {@link Player} before the game starts
     *
     * @param player the player to add
     * @throws PlayerAlreadyInGameException if the player is already registered
     * @throws InvalidPlayerCountException  if the 5-player cap is already reached
     * @throws InvalidGameStateException    if the game is not in {@link WaitingForPlayersState}
     */
    public void addPlayer(Player player) {
        validateState(WaitingForPlayersState.class);

        if (game.getPlayers().contains(player))
            throw new PlayerAlreadyInGameException("Player already exist in this game.");

        if (game.getPlayers().size() >= maxPlayers)
            throw new InvalidPlayerCountException("Maximum player number reached");

        // check for duplicate nickname
        if (game.getPlayers().stream().anyMatch(p -> p.getNickname().equals(player.getNickname())))
            throw new PlayerAlreadyInGameException("Nickname already taken in this game.");

        game.addPlayer(player);
        gameEventBroker.publish(new AddPlayerEvent("Controller", player.getNickname()));
    }

    /**
     * Removes a player while the game is still in lobby.
     *
     * @param nickname player nickname
     * @return {@code true} if removed, {@code false} otherwise
     */
    public boolean removePlayer(String nickname) {
        validateState(WaitingForPlayersState.class);
        return game.removePlayer(nickname);
    }

    /**
     * Checks whether the lobby contains the exact number of players required to start.
     *
     * @return {@code true} if the player count equals the configured maximum player limit
     */
    public boolean canStartGame() {
        return game.getPlayers().size() == maxPlayers;
    }

    /**
     * Requests the FSM to transition into game setup.
     */
    public void requestStartGame() {
        validateState(WaitingForPlayersState.class);
        if (!canStartGame())
            throw new IllegalStateException("Lobby is not ready to start");
        gameEventBroker.publish(new StartGameEvent("Controller"));
    }

    /**
     * Returns the player object associated with the given username.
     *
     * @param nickname Player's nickname
     * @return the player object, or null if no player with the given username is registered
     */
    public Player getPlayer(String nickname) {
        return game.getPlayers().stream()
                .filter(p -> p.getNickname().equals(nickname))
                .findFirst()
                .orElse(null);
    }

    /**
     * Determines the winner(s) of the match after the game has ended.<p>
     * Extracts the sorted leaderboard and identifies the top-ranked player.
     * If multiple players share the exact highest score in both prestige points and food, they are
     * proclaimed co-winners.
     *
     * @return the list of winning players
     * @throws InvalidGameStateException if the game is not in {@link EndGameState}
     */
    public List<Player> getWinners() {
        validateState(EndGameState.class);

        List<Player> leaderBoard = getLeaderBoard();
        if (leaderBoard.isEmpty())
            return new ArrayList<>();

        Player firstPlace = leaderBoard.getFirst();

        return leaderBoard.stream()
                .filter(p -> p.getPrestigePoint() == firstPlace.getPrestigePoint()
                        && p.getFood() == firstPlace.getFood())
                .toList();
    }

    /**
     * Updates the DB entry on the end of the game
     *
     * @throws RuntimeException in case the connection to the DB was unsuccessful
     */
    public void updateDB() {

        validateState(EndGameState.class);

        Database db = Database.getInstance();
        try {
            db.connect();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        String gameUUID = UUID.randomUUID().toString();

        db.insertNewGame(gameUUID, maxPlayers);

        for (Player player : game.getPlayers()) {
            String playerID = UUID.nameUUIDFromBytes(player.getNickname().getBytes()).toString();
            db.insertNewPlayer(playerID, player.getNickname());
            db.insertPlayerPoints(gameUUID, playerID, player.getPrestigePoint() + player.getFood());
        }
    }

    /**
     * Updates the DB entry on the end of the game in case all players but one disconnected
     *
     * @param lastManStanding Last proud player waiting for the game to crown him as the rightful winner
     * @throws RuntimeException in case the connection to the DB was unsuccessful
     */
    public void lastManStandingToDB(Player lastManStanding) {

        Database db = Database.getInstance();
        try {
            db.connect();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        String gameUUID = UUID.randomUUID().toString();

        db.insertNewGame(gameUUID, maxPlayers);

        String playerID = UUID.nameUUIDFromBytes(lastManStanding.getNickname().getBytes()).toString();
        db.insertNewPlayer(playerID, lastManStanding.getNickname());
        db.insertPlayerPoints(gameUUID, playerID, lastManStanding.getPrestigePoint() + lastManStanding.getFood());
    }

    /**
     * Calculates and returns the final match leaderboard sorted in descending order.<p>
     * Players are ranked primarily by their accumulated prestige points. In case of a tie in prestige points,
     * the tie-breaker rule is applied by comparing the amount of food remaining in each player's supply.
     *
     * @return as ordered list of players, sorted by their final score
     * @throws InvalidGameStateException if the game is not in {@link EndGameState}
     */
    public List<Player> getLeaderBoard() {
        validateState(EndGameState.class);

        return game.getPlayers().stream().sorted((p1, p2) -> {
            int scoreCompare = Integer.compare(p2.getPrestigePoint(), p1.getPrestigePoint());
            if (scoreCompare != 0)
                return scoreCompare;

            return Integer.compare(p2.getFood(), p1.getFood());
        }).toList();
    }

    //------------------PLAYERS ACTIONS------------------

    /**
     * Takes cards from the board by their IDs ({@code CARD_number}).<p>
     * Each ID is looked up first in the upper row, then in the lower row.
     * Once all cards have been taken, the player's path action is completed.
     *
     * @param player  the acting player
     * @param cardIDs list of cardIDs chosen by the player
     * @throws InvalidCardSelectionException if a chosen card is an event card
     * @throws InvalidGameStateException     if the game is not in {@link PickCardState}
     * @throws IndexOutOfBoundsException     if a card isn't found on the board
     */
    public void takeCards(Player player, List<String> cardIDs) {
        validateState(PickCardState.class);

        validateTurn(player);

        List<Card> currentRows = new ArrayList<>(game.getBoard().getUpperRow());
        currentRows.addAll(game.getBoard().getLowerRow());

        InputValidator.validate(player, cardIDs, currentRows);

        for (String cardID : cardIDs) {
            int upperIndex = getIndex(cardID, game.getBoard().getUpperRow());

            if (upperIndex >= 0)
                game.takeFromUpperRow(player, upperIndex);
            else
                game.takeFromLowerRow(player, getIndex(cardID, game.getBoard().getLowerRow()));

        }

        game.completePathAction(player);
        reconnectedPlayer.remove(player);
        turnOrder.remove(player);

        if (getPlayerOrder().isEmpty()) {
            turnOrder = new ArrayList<>(game.getTotemOrder());
            gameEventBroker.publish(new ResolveEvent("Controller"));
        }
    }

    /**
     * Executes the actions of the offer card occupied by the given player.<p>
     * The instant food reward is applied immediately; the caller must use the
     * returned DTO to resolve any pending card selections.
     *
     * @param player the acting player
     * @return as {@link OfferCardDTO} describing the number of cards the player
     * may pick from the upper or lower row
     * @throws IllegalStateException if the game isn't in the correct phase
     */
    public OfferCardDTO executeActions(Player player) {
        validateState(PickCardState.class);
        validateTurn(player);

        game.executeInstantAction(player);
        OfferCard offerCard = game.getPath().stream()
                .filter(card -> card.getOccupant() != null && card.getOccupant().equals(player))
                .findFirst()
                .orElse(null);

        return offerCard != null ? DTOMapper.toDTO(offerCard) : new OfferCardDTO(' ', null, 0, 0, 0);
    }

    /**
     * Places the current player's totem on the selected path card.
     *
     * @param player the acting player
     * @param pathID the id of the path card to occupied
     * @throws SlotAlreadyOccupiedException if the slot is occupied
     * @throws IndexOutOfBoundsException    if the index is out of range
     * @throws InvalidGameStateException    if the game is not in {@link TotemPlacingState}
     */
    public void placeTotem(Player player, char pathID) {
        validateState(TotemPlacingState.class);

        validateTurn(player);

        int index = -1;
        List<OfferCard> path = game.getPath();

        for (int i = 0; i < path.size(); i++)
            if (path.get(i).getId() == pathID) {
                index = i;
                break;
            }

        if (index < 0 || index >= path.size())
            throw new IndexOutOfBoundsException(index);

        if (path.get(index).isOccupied())
            throw new SlotAlreadyOccupiedException(index);


        game.placeTotem(player, path.get(index).getId());
        reconnectedPlayer.remove(player);
        turnOrder.remove(player);

        if (getPlayerOrder().isEmpty()) {
            turnOrder = new ArrayList<>(game.getPathOrder());

            for (Player p : getPlayers())
                for (BuildingCard bc : p.getBuildings())
                    if (bc.getEffect().onEndRound() != null)
                        turnOrder.add(p);

            gameEventBroker.publish(new TakeCardsEvent("Controller"));
        }
    }

    /**
     * Return the ordered list of players that are expected to act in the current game phases.<p>
     * During {@link TotemPlacingState}, the order corresponds to the {@link TurnOrderCard}.
     * During {@link PickCardState}, the order corresponds to the path resolution order, followed by players that
     * still have buildings with end-round effect.
     * The reconnected players are add at the end of the natural order.
     *
     * @return the ordered list of players for the current phase
     */
    public List<Player> getPlayerOrder() {
        List<Player> order = new ArrayList<>();

        for (Player p : turnOrder)
            if (p != null && p.connected)
                order.add(p);

        if (!reconnectedPlayer.isEmpty()) {
            List<Player> finalOrder = new ArrayList<>();

            //Player whose already connected
            order.forEach(p -> {
                if (!reconnectedPlayer.contains(p) && p.connected)
                    finalOrder.add(p);
            });

            //Reconnected player add last
            reconnectedPlayer.forEach(p -> {
                if (order.contains(p) && p.connected)
                    finalOrder.add(p);
            });

            return finalOrder;
        }

        return order;
    }

    /**
     * Marks a player as disconnected.
     *
     * @param player the disconnected player
     */
    public void disconnect(Player player) {
        player.connected = false;
        reconnectedPlayer.remove(player);
    }

    /**
     * Marks a player as reconnected.
     * Reconnected players are temporarily moved to the end of the
     * action order for the current phase.
     *
     * @param player the reconnected player
     */
    public void reconnect(Player player) {
        player.connected = true;
        reconnectedPlayer.add(player);
    }

    //------------------HELPERS------------------

    /**
     * Searches for a card ID inside the specified row.
     *
     * @param cardID the identifier of the card to search
     * @param row    the row in which the card is searched
     * @return the index of the card if found, otherwise -1
     */
    private int getIndex(String cardID, List<Card> row) {
        for (int i = 0; i < row.size(); i++)
            if (row.get(i).getId().equals(cardID))
                return i;

        return -1;
    }

    /**
     * Validates that the current FSM state matches the expected state.
     *
     * @param state the expected state class
     * @throws InvalidGameStateException if the current state differs from the expected one
     */
    private void validateState(Class<? extends State<Controller>> state) {

        @SuppressWarnings("unchecked")
        Class<? extends State<Controller>> currentState = (Class<? extends State<Controller>>) gameFSM.getCurrentState().getClass();

        if (!currentState.equals(state)) {
            throw new InvalidGameStateException(state, currentState);
        }
    }

    /**
     * Validates that the current player matches the expected player.
     *
     * @param player the expected player
     * @throws InvalidPlayerTurnException if the expected player isn't the current one
     */
    private void validateTurn(Player player) {
        if (!getCurrentPlayer().equals(player))
            throw new InvalidPlayerTurnException("");
    }

    /**
     * Return the player currently expected to act.
     *
     * @return the current active player
     */
    public Player getCurrentPlayer() {
        return getPlayerOrder().getFirst();
    }

    /**
     * Checks whether the game has reached the end-game state.
     *
     * @return {@code true} if the game is over, {@code false} otherwise
     */
    public boolean isGameOver() {
        return gameFSM.getCurrentState().getClass().equals(EndGameState.class);
    }

    /**
     * Forces the current game phase to end by publishing the corresponding transition event.
     * Intended for exceptional situation such as player disconnections.
     */
    public void skipState() {
        if (this.gameFSM.getCurrentState().getClass().equals(TotemPlacingState.class)) {
            turnOrder = new ArrayList<>(game.getPathOrder());

            for (Player p : getPlayers())
                for (BuildingCard bc : p.getBuildings())
                    if (bc.getEffect().onEndRound() != null)
                        turnOrder.add(p);

            gameEventBroker.publish(new TakeCardsEvent("Controller"));
        }

        if (this.gameFSM.getCurrentState().getClass().equals(PickCardState.class)) {
            turnOrder = new ArrayList<>(game.getTotemOrder());
            gameEventBroker.publish(new ResolveEvent("Controller"));
        }
    }

    //------------------DTOs BUILDER------------------

    /**
     * Creates a snapshots of the current game state.<p>
     * The produced DTO contains all the information required by the client to render the current match state.
     *
     * @return {@link GameDTO} representing the current game state
     */
    public GameDTO gameSnapshot() {
        return DTOMapper.toDTO(game, gameFSM, getPlayerOrder());
    }

    /**
     * Creates a DTO representation of the final leaderboard.
     *
     * @return the leaderboard DTO
     */
    public LeaderBoardDTO leaderBoardDTO() {
        return DTOMapper.toDTO(getLeaderBoard());
    }

    /**
     * Returns all players currently participating in the game.
     *
     * @return a copy of the players list
     */
    public List<Player> getPlayers() {
        return new ArrayList<>(game.getPlayers());
    }
}