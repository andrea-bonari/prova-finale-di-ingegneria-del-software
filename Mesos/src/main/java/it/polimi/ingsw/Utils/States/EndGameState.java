package it.polimi.ingsw.Utils.States;

import it.polimi.ingsw.Controller.Controller;

/**
 * Final state reached when the game ends.
 */
public class EndGameState extends State<Controller> {

    /**
     * Creates the end-game state.
     *
     * @param controller game controller context
     */
    public EndGameState(Controller controller) {
        super(controller);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void onEntry() {
        context.endGame();
        context.updateDB();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return  "EndGameState";
    }
}
