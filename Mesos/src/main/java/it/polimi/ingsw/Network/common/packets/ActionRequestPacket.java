package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.ActionRequestDTO;
import it.polimi.ingsw.View.ViewInterface;

/**
 * Packet carrying an action request from the server to the client.
 */
public class ActionRequestPacket implements Packet {
    private final ActionRequestDTO request;

    public ActionRequestPacket(ActionRequestDTO request) {
        this.request = request;
    }

    public ActionRequestDTO getRequest() {
        return request;
    }

    @Override
    public void execute(ViewInterface handler) {
        handler.request(request);
    }
}
