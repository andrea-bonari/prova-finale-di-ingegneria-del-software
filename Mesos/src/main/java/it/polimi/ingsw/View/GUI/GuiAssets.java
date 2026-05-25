package it.polimi.ingsw.View.GUI;

import java.util.Objects;

public final class GuiAssets {

    private GuiAssets() {
    }

    public static String url(String fileName) {
        return Objects.requireNonNull(GuiAssets.class.getResource("/gui/" + fileName), "Missing GUI asset: " + fileName)
                .toExternalForm();
    }
}