package it.polimi.ingsw.client;

import it.polimi.ingsw.dtos.GameDTO;
import it.polimi.ingsw.model.cards.Card;
import it.polimi.ingsw.model.cards.TribeCard;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.network.client.Session;
import it.polimi.ingsw.network.client.SessionFactory;
import it.polimi.ingsw.network.common.packets.Packet;
import it.polimi.ingsw.network.common.packets.PacketHandlerContext;
import it.polimi.ingsw.utils.CardLoader;
import it.polimi.ingsw.utils.states.PickCardState;
import it.polimi.ingsw.utils.states.TotemPlacingState;
import it.polimi.ingsw.view.ViewInterface;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;

/**
 * Controller responsible for coordinating the communication between the server, the local game state, and the user view.<p>
 * The controller manages:
 * <ul>
 *     <li>Connection establishment through socket or RMI sessions</li>
 *     <li>Initial handshake and username registration</li>
 *     <li>Incoming packet handling through the {@link EventBus}</li>
 *     <li>Local synchronisation of the player's state</li>
 *     <li>Delegation of user interaction to the {@link ViewInterface}</li>
 *     <li>Turn-based action execution according to the current game state</li>
 * </ul>
 * The controller maintains a local copy of:
 * <ul>
 *     <li>The current {@link GameDTO}</li>
 *     <li>The local {@link Player}</li>
 *     <li>All available cards loaded from resources</li>
 * </ul>
 * Communication with the server is event-driven and relies on packets received
 * asynchronously from the active {@link Session}.
 */
public class ClientController implements PacketHandlerContext {
    private final ViewInterface view;
    private final ClientConfig config;
    private Session session;
    private final EventBus bus = new EventBus();

    //local resource for view
    private Player me;
    private final HashMap<String, Card> cards = new HashMap<>(initializeLocalCard(CardLoader.loadTribeCard()));

    private GameDTO lastState;

    private String pendingUsername;
    private Runnable pendingAction = null;

    private boolean inUsernamePhase = true;

    /**
     * Class Constructor
     *
     * @param config The configuration settings for the client, including connection type, host, port, and UI preference.
     * @param view   The user interface implementation that will be used for interaction with the player.
     * @throws IOException if an I/O error occurs during initialization of the client controller.
     */
    public ClientController(ClientConfig config, ViewInterface view) throws IOException {
        this.config = config;
        this.view = view;
    }

    /**
     * Starts the client lifecycle.<p>
     * The execution flow consists of:
     * <ol>
     *     <li>Initializing the view dependencies</li>
     *     <li>Starting the heartbeat background task</li>
     *     <li>Executing the username handshake</li>
     *     <li>Connecting to the server</li>
     *     <li>Entering the main packet-processing loop</li>
     * </ol>
     * Incoming packets are consumed from the {@link EventBus} and delegated
     * to the appropriate view or local synchronization logic.
     * This method blocks indefinitely until the client is terminated
     *
     * @throws InterruptedException if the client thread is interrupted while waiting for packets
     * @throws IOException          if an I/O error occurs during initialization
     */
    public void run() throws InterruptedException, IOException {
        //SHUTDOWN hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                session.disconnect();
            } catch (Exception ignored) {
            }
        }));

        view.setDependencies(cards, CardLoader.loadPath(), this);

        //CONNECTION
        session = connectToServer();

        //HB start
        Heartbeat heartbeat = new Heartbeat(() -> view.showError("Lost connection to server"));
        Thread heartbeatThread = new Thread(heartbeat);
        heartbeatThread.setDaemon(true);
        heartbeatThread.start();

        Thread pingThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(5000);
                    session.sendPing();
                } catch (Exception _) {
                }
            }
        });
        pingThread.setDaemon(true);
        pingThread.start();

        view.intro();
        view.askPlayerUsername(session, this, false);

        //MAIN LOOP
        while (!Thread.currentThread().isInterrupted()) {
            try {
                Packet packet = bus.take();

                if (packet == null) break;

                packet.execute(this);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        heartbeatThread.interrupt();
        pingThread.interrupt();
    }

    //CONNECTION

    /**
     * Continuously attempts to establish a connection with the server using the transport
     * protocol specified in the {@link ClientConfig}.<p>
     * Supported connection types are:
     * <ul>
     *     <li>{@code socket}</li>
     *     <li>{@code rmi}</li>
     * </ul>
     * If the connection attempt fails, the method waits two seconds before retrying.
     *
     * @return the initialized {@link Session}
     */
    private Session connectToServer() {
        while (true) {
            try {
                return switch (config.connectionType) {
                    case "socket" -> SessionFactory.createSocketSession(config.host, config.port, bus::post);
                    case "rmi" -> SessionFactory.createRMISession(config.host, config.port, bus::post);
                    default -> throw new IllegalStateException("Unexpected connection type: " + config.connectionType);
                };
            } catch (Exception e) {
                System.err.println("[ERROR] Failed to connect to server: " + e.getMessage());
                System.out.println("Retrying connecting in 2 seconds...");
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException _) {
                }
            }
        }
    }

    //GETTER & SETTER
    @Override
    public Session getSession() {
        return session;
    }

    @Override
    public ViewInterface getView() {
        return view;
    }

    @Override
    public ClientController getClientController() {
        return this;
    }

    @Override
    public Player getLocalPlayer() {
        return me;
    }

    @Override
    public void setLocalPlayer(Player player) {
        me = player;
    }

    @Override
    public String getPendingUsername() {
        return pendingUsername;
    }

    /**
     * Sets the temporary username chosen by the user during the initial handshake phase,
     * pending availability confirmation and official registration from the server.
     *
     * @param username the username requested by the local player
     */
    public void setPendingUsername(String username) {
        pendingUsername = username;
    }

    @Override
    public boolean isInUsernamePhase() {
        return inUsernamePhase;
    }

    @Override
    public void setInUsernamePhase(boolean active) {
        inUsernamePhase = active;
    }

    @Override
    public void setLobbySelectionActive(boolean active) {
    }

    @Override
    public Runnable getPendingAction() {
        return pendingAction;
    }

    @Override
    public void clearPendingAction() {
        pendingAction = null;
    }

    @Override
    public void setLastGameState(GameDTO dto) {
        lastState = dto;
    }

    //DOMAIN LOGIC

    /**
     * Checks whether the local player is currently the active player.<p>
     * The active player is assumed to be the first player in the turn order list.
     *
     * @return {@code true} if it is the local player's turn; {@code false} otherwise
     */
    @Override
    public synchronized boolean isMyTurn() {
        if (lastState == null || lastState.turnOrder() == null || lastState.turnOrder().isEmpty())
            return false;

        return lastState.players().getFirst().id().equals(me.getId());
    }

    /**
     * Syncs the local {@link Player} (food, prestige, new tribe cards)
     *
     * @param dto the latest {@link GameDTO} to sync
     */
    @Override
    public synchronized void updateLocalPlayer(GameDTO dto) {
        if (me == null) {
            dto.players().stream()
                    .filter(p -> p.nickname().equals((pendingUsername)))
                    .findFirst()
                    .ifPresent(p -> {
                        me = new Player(p.id(), p.nickname());
                        view.setPlayer(me);
                    });
        } else {
            dto.players().stream()
                    .filter(p -> p.nickname().equals((me.getNickname())))
                    .findFirst()
                    .ifPresent(p -> {
                        List<String> localCardsIDs = me.getTribe().getCards().stream().map(Card::getId).toList();

                        p.tribe().stream()
                                .filter(id -> !localCardsIDs.contains(id))
                                .forEach(id -> me.addToTribe((TribeCard) cards.get(id)));

                        me.setFood(p.food());
                        me.setPrestigePoint(p.prestige());
                    });
        }
    }

    /**
     * Execute the action requested by the current game state.<p>
     * Depending on the active state, the controller delegates the
     * interaction to the corresponding view method
     */
    @Override
    public synchronized void executeCurrentTurnAction() {
        if (lastState == null) return;

        if (lastState.connectedPlayers() == 1) {
            clearPendingAction();
            view.showMessage("You're the last player in game, so your turn is suspended. Waiting for players reconnection");
            return;
        }

        switch (lastState.gameState()) {
            case TotemPlacingState.STATE_NAME -> {
                pendingAction = () -> view.askPlaceTotem(session);
                pendingAction.run();
            }
            case PickCardState.STATE_NAME -> {
                pendingAction = () -> view.askPickCards(session, getRequestAmount());
                pendingAction.run();
            }
            default -> clearPendingAction();
        }
    }

    /**
     * Retrieves the amount of cards that the local player is allowed to pick from the upper and lower boards row.<p>
     * The information is extracted from the path cell currently occupied by the local player.
     *
     * @return an array where:
     * <ul>
     *     <li>index: {@code 0} represents the allowed upper-row amount</li>
     *     <li>index: {@code 1} represents the allowed lower-row amount</li>
     * </ul>
     */
    private int[] getRequestAmount() {
        if (me == null || lastState == null)
            return new int[]{0, 0};

        return lastState.path().stream()
                .filter(c -> (c.occupantID() != null && c.occupantID().equals(me.getId())))
                .findFirst()
                .map(c -> new int[]{c.upperAmount(), c.lowerAmount()})
                .orElse(new int[]{0, 0});
    }

    //HELPER

    /**
     * Creates a lookup table that associates each card ID with its corresponding card instance.
     *
     * @param cards the list of cards to index
     * @return a {@link HashMap} mapping card IDs to cards
     */
    private HashMap<String, Card> initializeLocalCard(List<Card> cards) {
        HashMap<String, Card> table = new HashMap<>();

        for (Card c : cards)
            table.put(c.getId(), c);

        return table;
    }
}
