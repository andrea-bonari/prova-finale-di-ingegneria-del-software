package it.polimi.ingsw.Events;

import it.polimi.ingsw.DTOs.GameDTO;

public class GameUpdatedEvent extends Event {


    private final GameDTO gameDTO;

    /**
     * Class Constructor.
     *
     * @param senderID ID of the sender of such event.
     */
    public GameUpdatedEvent(String senderID, GameDTO gameDTO) {
        super(senderID);
        this.gameDTO = gameDTO;
    }

    // TODO SEND GAME DTO
}
