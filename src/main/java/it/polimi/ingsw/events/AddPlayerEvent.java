package it.polimi.ingsw.events;


/**
 * Event that is sent when a player is added to the game.
 */
public class AddPlayerEvent extends Event {
    private final String nickname;

    /**
     * Class Constructor.
     *
     * @param senderID ID of the sender of such event.
     * @param nickname Nickname of the player that has been added to the game.
     */
    public AddPlayerEvent(String senderID, String nickname) {
        super(senderID);
        this.nickname = nickname;
    }

    /**
     * Getter for the nickname of the player that has been added to the game.
     *
     * @return the nickname of the player that has been added to the game.
     */
    public String getNickname() {
        return nickname;
    }
}
