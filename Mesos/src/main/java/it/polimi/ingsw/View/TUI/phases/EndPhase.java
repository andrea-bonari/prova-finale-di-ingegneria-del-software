package it.polimi.ingsw.View.TUI.phases;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.View.TUI.Phase;
import it.polimi.ingsw.View.TUI.Screen;
import it.polimi.ingsw.View.TUI.TuiEvent;

/**
 * Terminal phase shown when the game ends.
 * <p>
 * Renders the final game state and waits for the user to acknowledge
 * (press Enter) before exiting the client.
 */
public class EndPhase implements Phase {
    private final String myID;
    private final GameDTO finalState;

    public EndPhase(String myID, GameDTO finalState) {
        this.myID = myID;
        this.finalState = finalState;
    }

    @Override
    public void onEnter(Screen screen) {
        screen.printEnd(finalState, myID);
        screen.printPrompt("Press Enter to exit.");
    }

    @Override
    public Phase handle(TuiEvent event, Session session, Screen screen) {
        if (event instanceof TuiEvent.UserInput) {
            System.exit(0);
        }
        return this;
    }
}
