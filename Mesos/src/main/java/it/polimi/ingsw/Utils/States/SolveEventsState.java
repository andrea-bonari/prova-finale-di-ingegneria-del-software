package it.polimi.ingsw.Utils.States;

import it.polimi.ingsw.Controller.Controller;
import it.polimi.ingsw.Events.EndGameEvent;
import it.polimi.ingsw.Events.GameUpdatedEvent;
import it.polimi.ingsw.Events.Handlers.EventBroker;
import it.polimi.ingsw.Events.PlaceTotemEvent;

public class SolveEventsState extends State<Controller> {

    private final EventBroker gameEventBroker;

    public SolveEventsState(Controller controller, EventBroker gameEventBroker) {
        super(controller);
        this.gameEventBroker = gameEventBroker;
    }

    @Override
    public void onEntry() {
        context.nextRound();

        // Aggiungere modo per capire dal controller se abbiamo finito la partita o nuovo round
        gameEventBroker.publish(new PlaceTotemEvent("server"));
        // oppure
        gameEventBroker.publish(new EndGameEvent("server"));
    }

    @Override
    public void onExit() {
        gameEventBroker.publish(new GameUpdatedEvent("server", context.gameSnapshot()));
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return true;
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

}


