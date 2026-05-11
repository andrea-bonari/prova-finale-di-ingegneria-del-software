package it.polimi.ingsw.View.TUI;

import it.polimi.ingsw.Network.client.Session;

public interface Phase {
    void onEnter(Screen screen);

    Phase handle(TuiEvent event, Session session, Screen screen);
}
