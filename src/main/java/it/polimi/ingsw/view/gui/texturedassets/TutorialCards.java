package it.polimi.ingsw.view.gui.texturedassets;

import it.polimi.ingsw.utils.AssetResolver;
import it.polimi.ingsw.view.gui.utils.TexturedAsset;

import java.util.List;

public interface TutorialCards {
    public final class TutorialCardEvents implements TexturedAsset {
        @Override
        public List<String> getTexturePaths() {
            return AssetResolver.getTextures("tutorial.events");
        }

        @Override
        public String getName() {
            return AssetResolver.getName("tutorial.events");
        }

        @Override
        public String getDescription() {
            return AssetResolver.getDescription("tutorial.events");
        }
    }

    public final class TutorialCardEnd implements TexturedAsset {
        @Override
        public List<String> getTexturePaths() {
            return AssetResolver.getTextures("tutorial.end");
        }

        @Override
        public String getName() {
            return AssetResolver.getName("tutorial.end");
        }

        @Override
        public String getDescription() {
            return AssetResolver.getDescription("tutorial.end");
        }
    }
}
