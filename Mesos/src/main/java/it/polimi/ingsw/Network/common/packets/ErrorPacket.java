package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.View.ViewInterface;

/**
 * Packet carrying an error message for the client.
 */
public class ErrorPacket implements Packet {
    private final String message;

    /**
     * Creates an error packet with a human-readable message.
     *
     * @param message error message
     */
    public ErrorPacket(String message) {
        this.message = message;
    }

    /**
     * Returns the error message.
     *
     * @return error message
     */
    public String getMessage() {
        return message;
    }

    @Override
    public void execute(ViewInterface handler) {
        handler.showError(message);
    }
}
