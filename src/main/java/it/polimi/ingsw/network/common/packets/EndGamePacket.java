package it.polimi.ingsw.network.common.packets;

import it.polimi.ingsw.dtos.DatabaseDTO;
import it.polimi.ingsw.dtos.LeaderBoardDTO;

/**
 * Packet broadcasted when the match ends, carrying finals score and global leaderboard.
 */
public class EndGamePacket implements Packet {

    private final LeaderBoardDTO leaderBoard;
    private final DatabaseDTO databaseDTO;

    /**
     * Constructs a new EndGamePacket with the specified leaderboard and database information.
     *
     * @param leaderBoardDTO the leaderboard information for the match that just ended
     * @param databaseDTO    the global leaderboard information from the database
     */
    public EndGamePacket(LeaderBoardDTO leaderBoardDTO, DatabaseDTO databaseDTO) {
        this.leaderBoard = leaderBoardDTO;
        this.databaseDTO = databaseDTO;
    }

    /**
     * {@inheritDoc}<p>
     * Clears active match states, instructs the view to render both match and global
     * standings, and prompt the user to return to the main lobby interface.
     *
     * @param context the execution context containing state and views primitives
     */
    @Override
    public void execute(PacketHandlerContext context) {
        context.getView().showLeaderBoard(leaderBoard);
        context.getView().showGlobalLeaderBoard(databaseDTO);
        context.getView().askReturnToLobby(context.getSession());

        context.setLobbySelectionActive(false);
        context.setLastGameState(null);
        context.setLocalPlayer(null);
    }
}
