package it.polimi.ingsw.View.TUI;

import it.polimi.ingsw.Network.client.Session;

/**
 * Interface representing a phase of the game in the Text User Interface (TUI).
 * Each phase defines how to render the screen and how to handle user input and server events.
 */
public interface Phase {
    /**
     * Called when the phase is entered.
     * @param screen The screen to render.
     */
    void onEnter(Screen screen);

    /**
     * Handles a user event.
     * @param event The user event.
     * @param session The client session.
     * @param screen The screen to render.
     * @return The next phase, or this phase if no transition is needed.
     */
    Phase handle(TuiEvent event, Session session, Screen screen);
}
