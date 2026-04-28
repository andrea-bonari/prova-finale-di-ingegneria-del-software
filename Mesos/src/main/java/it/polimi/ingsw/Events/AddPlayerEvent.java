package it.polimi.ingsw.Events;

public class AddPlayerEvent extends Event {


    private final String nickname;
    /**
     * Class Constructor.
     *
     * @param senderID ID of the sender of such event.
     */
    public AddPlayerEvent(String senderID, String nickname) {
        super(senderID);
        this.nickname = nickname;
    }

    public String getNickname() {
        return nickname;
    }
}
