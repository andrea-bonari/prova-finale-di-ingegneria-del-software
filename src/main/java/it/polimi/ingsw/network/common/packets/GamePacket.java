package it.polimi.ingsw.network.common.packets;

import it.polimi.ingsw.dtos.GameDTO;

/**
 * Packet delivering full game state updates from the server to the client.<p>
 * This packet is responsible for synchronizing local data models, updating visual
 * interface, and determining if the local player needs to perform an action.
 */
public class GamePacket implements Packet {

    private final GameDTO dto;

    /**
     * Constructs a new GamePacket with the specified game state data transfer object.
     *
     * @param dto the game state data transfer object
     */
    public GamePacket(GameDTO dto) {
        this.dto = dto;
    }

    /**
     * {@inheritDoc}<p>
     * Resets transient lobby flags, updates the local match state and local player models,
     * refreshes the graphics view, and evaluates if is the client's turn to act.
     *
     * @param context
     */
    @Override
    public void execute(PacketHandlerContext context) {
        context.clearPendingAction();
        context.setLobbySelectionActive(false);

        context.setLastGameState(dto);
        context.updateLocalPlayer(dto);

        context.getView().update(dto);

        if (context.isMyTurn()) {
            try {
                Thread.sleep(100);
            } catch (InterruptedException _) {
            }

            context.executeCurrentTurnAction();
        }
    }
}
