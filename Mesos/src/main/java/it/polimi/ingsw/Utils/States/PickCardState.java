package it.polimi.ingsw.Utils.States;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.DTOs.ActionRequestDTO;
import it.polimi.ingsw.Events.Handlers.EventBroker;
import it.polimi.ingsw.Model.Player;
import it.polimi.ingsw.Network.common.packets.ActionRequestPacket;
import it.polimi.ingsw.Network.server.ConnectionManager;

/**
 * State in which players resolve card-picking actions.
 */
public class PickCardState extends State<Controller> {

    EventBroker<?> gameEventBroker;

    /**
     * Creates the pick-card state.
     *
     * @param controller game controller context
     * @param gameEventBroker event broker associated with the game lifecycle
     */
    public PickCardState(Controller controller, EventBroker<?> gameEventBroker) {
        super(controller);
        this.gameEventBroker = gameEventBroker;
    }


    @Override
    public void onEntry() {
        ConnectionManager cm = ConnectionManager.getInstance();

        Player firstPlayer = context.getPlayerOrder().getFirst();

        ActionRequestPacket p = new ActionRequestPacket(
                new ActionRequestDTO(ActionRequestDTO.Type.TAKE_CARD,
                        context.executeActions(firstPlayer).upperAmount(),
                        context.executeActions(firstPlayer).lowerAmount())
        );

        cm.sendToPlayer(firstPlayer.getNickname(), p);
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
        return  "PickCardState";
    }

}
