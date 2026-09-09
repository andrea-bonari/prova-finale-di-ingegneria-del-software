package it.polimi.ingsw.view.gui.screens;

public interface Screen {
    default String getScreenId() {
        return this.getClass().getSimpleName();
    }
}
