package it.polimi.ingsw.network.common.packets;

/**
 * Packet containing descriptive error or failure message sent by the server.
 */
public class ErrorPacket implements Packet {

    private final String error;

    /**
     * Constructs a new ErrorPacket with the specified error message.
     *
     * @param error the error message to be sent
     */
    public ErrorPacket(String error) {
        this.error = error;
    }

    /**
     * {@inheritDoc}<p>
     * Display the error message via the view. If the error happened during the initial handshake,
     * it reprompts for the username. If a game action was interrupted, it returns the
     * pending action to let the user try again.
     *
     * @param context the execution context containing state and views primitives
     */
    @Override
    public void execute(PacketHandlerContext context) {
        context.getView().showError(error);

        if (context.isInUsernamePhase())
            context.getView().askPlayerUsername(context.getSession(), context.getClientController(), true);

        if (context.getPendingAction() != null)
            context.getPendingAction().run();
    }
}