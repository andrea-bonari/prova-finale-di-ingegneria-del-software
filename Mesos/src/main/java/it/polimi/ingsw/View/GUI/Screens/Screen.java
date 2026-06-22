package it.polimi.ingsw.View.GUI.Screens;

public interface Screen {
    default String getScreenId() {
        return this.getClass().getSimpleName();
    }
}
