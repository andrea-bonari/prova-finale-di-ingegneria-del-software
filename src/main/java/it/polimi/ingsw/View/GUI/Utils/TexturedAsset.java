package it.polimi.ingsw.View.GUI.Utils;

import java.util.List;

/**
 * Interface implemented by all the assets that have textures to be displayed in the GUI, such as cards and totems.
 */
public interface TexturedAsset {
    /**
     * @return a list of paths to the texture to be displayed, stacked in the order they should be displayed.
     */
    List<String> getTexturePaths();

    /**
     * @return the name of the asset.
     */
    String getName();

    /**
     * @return a description of the asset, to be displayed in the card details.
     */
    String getDescription();
}
