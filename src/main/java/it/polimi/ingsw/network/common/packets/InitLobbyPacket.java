package it.polimi.ingsw.network.common.packets;

import it.polimi.ingsw.dtos.LobbyStatusDTO;
import it.polimi.ingsw.model.Player;

import java.util.UUID;

/**
 * Packet sent by the server to initialize the lobby selection phase for the client.<p>
 * It handles local player registration and routes the user to the lobby selection menu,
 * mapping potential retry states if a connection to a full lobby was attempted.
 */
public class InitLobbyPacket implements Packet {

    private final LobbyStatusDTO dto;
    private final UUID id;
    private boolean retry;

    /**
     * Constructs the InitLobbyPacket.
     *
     * @param lobbies the current status of all available lobbies
     * @param id      the unique UUID assigned by the server to this client
     * @param retry   {@code true} if this initialization is a retry after a failed connection attempt
     */
    public InitLobbyPacket(LobbyStatusDTO lobbies, UUID id, boolean retry) {
        this.dto = lobbies;
        this.id = id;
        this.retry = retry;
    }

    /**
     * {@inheritDoc}<p>
     * Switches the client out of the username phase, binds the player's unique UUID to their
     * requested username if not already initialized, and prompts the view to display the lobby selection.
     *
     * @param context the execution context containing state and views primitives
     */
    @Override
    public void execute(PacketHandlerContext context) {
        context.setInUsernamePhase(true);

        if (context.getLocalPlayer() == null) {
            Player newPlayer = new Player(id.toString(), context.getPendingUsername());
            context.setLocalPlayer(newPlayer);
            context.getView().setPlayer(newPlayer);
        }

        if (retry) {
            context.getView().showError("This lobby is full. Please chose another one, or create a new game.");
            context.getView().askLobbySelection(context.getSession(), dto);
        } else {
            context.setLobbySelectionActive(true);
            context.getView().askLobbySelection(context.getSession(), dto);
        }
    }
}