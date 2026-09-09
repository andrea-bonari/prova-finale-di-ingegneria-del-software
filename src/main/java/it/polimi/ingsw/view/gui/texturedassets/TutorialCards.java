package it.polimi.ingsw.view.gui.texturedassets;

import it.polimi.ingsw.view.gui.utils.TexturedAsset;

import java.util.List;

public interface TutorialCards {
    public final class TutorialCardEvents implements TexturedAsset {
        @Override
        public List<String> getTexturePaths() {
            return List.of("proprietary/tutorial_cards/tutorial_card_1.png");
        }

        @Override
        public String getName() {
            return "Events";
        }

        @Override
        public String getDescription() {
            return """
                    If there are Event cards in the bottom row, **resolve them**.
                    
                    If Sustenance is among the Events, resolve it last.
                    
                    In the rare case you have to resolve two events of the same type during the same round, resolve them following the Era order.
                    
                    There are 4 Event cards (Hunt, Shamanic Ritual, Cave Paintings and Sustenance) in each Era. The same Event shows increasing values from one Era to the next.
                    
                    __Remember: you cannot take Event cards to add to your tribe.__
                    
                    **Sustenance**
                    
                    Pay 1 Food token for each Character card in your tribe (Building cards do not count). If, after paying all the Food you have, you couldn't feed all your Characters, you lose the amount of Prestige Points indicated on the Event card for each Character you couldn't feed.
                    
                    You cannot choose to lose Prestige Points to avoid paying Food (for example, if you have 2 Characters and only 1 Food token, you must still pay 1 Food token and lose 2 PP; you cannot choose to lose 4 PP and keep the Food).
                    
                    In any case, keep all your Characters, even if you don't have enough Food to feed them all.
                    
                    __Remember: each Gatherer gives you a discount of 3 Food.__
                    
                    If there are multiple Events to resolve, Sustenance must be resolved last.
                    
                    **Hunt**
                    
                    Take 1 Food token and gain the amount of Prestige Points indicated on the Event card for each Hunter in your tribe.
                    
                    **Shamanic Ritual**
                    
                    The player with the most star icons in their tribe gains the Prestige Points indicated on the Event card.
                    
                    The player with the fewest star icons in their tribe loses the indicated Prestige Points.
                    
                    In case of a tie, all tied players gain or lose the indicated Prestige Points.
                    
                    **Cave Paintings**
                    
                    To gain Prestige Points with this Event, you must have a minimum number of Artists, as indicated by the Event card.
                    
                    If you have the number of Artists indicated by the Event Card in the top line, you lose the amount of Prestige Points indicated.
                    
                    If, on the other hand, you have the number of Artists indicated in the lower line, you gain the indicated amount of Prestige Points for each of your Artists.
                    """;
        }
    }

    public final class TutorialCardEnd implements TexturedAsset {
        @Override
        public List<String> getTexturePaths() {
            return List.of("proprietary/tutorial_cards/tutorial_card_2.png");
        }

        @Override
        public String getName() {
            return "End of the Game";
        }

        @Override
        public String getDescription() {
            return """
                    The game ends at the end of the 10th round when the Tribe deck is depleted, and it is no longer possible to restore the top row. At the end of this round, **resolve all visible Events**, including those in the top row. As usual, the Sustenance Event must be resolved last.
                    
                    Afterward, add the following Prestige Points (PP) to the total Prestige Points gained during the game:
                    
                    - **PP from Builders** in your tribe
                    - **10 PP for every 2 Artists** in your tribe
                    - **PP equal to the number of Inventors** in your tribe **multiplied by the number of different Invention icons** on the respective cards
                    - **PP from Buildings** in your tribe (PP illustrated on the card, plus PP derived from endgame effects)
                    
                    The player who, after this cound, has the most Prestige Points wins the game.
                    
                    In case of a tie, the tied player with the most Food wins.
                    In case of a further tie, the victory is shared.
                    """;
        }
    }
}
