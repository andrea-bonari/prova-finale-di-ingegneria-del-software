package it.polimi.ingsw.Utils.States;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.DTOs.ActionRequestDTO;
import it.polimi.ingsw.Events.Handlers.EventBroker;
import it.polimi.ingsw.Network.common.packets.ActionRequestPacket;
import it.polimi.ingsw.Network.server.ConnectionManager;

import javax.swing.*;
import java.util.List;

/**
 * State in which the current player chooses where to place the totem.
 */
public class TotemPlacingState extends State<Controller> {

    private final EventBroker<?> gameEventBroker;

    /**
     * Creates the totem-placing state.
     *
     * @param controller game controller context
     * @param gameEventBroker event broker associated with the game lifecycle
     */
    public TotemPlacingState(Controller controller, EventBroker<?> gameEventBroker) {
        super(controller);
        this.gameEventBroker = gameEventBroker;
    }


    @Override
    public void onEntry() {
        ConnectionManager cm = ConnectionManager.getInstance();

        String firstPlayerNickname = context.getPlayerOrder().getFirst().getNickname();

        ActionRequestPacket p = new ActionRequestPacket(
                new ActionRequestDTO(ActionRequestDTO.Type.PLACE_TOTEM)
        );

        cm.sendToPlayer(firstPlayerNickname, p);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return true;
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }


    @Override
    public String toString() {
        return  "TotemPlacingState";
    }
}
