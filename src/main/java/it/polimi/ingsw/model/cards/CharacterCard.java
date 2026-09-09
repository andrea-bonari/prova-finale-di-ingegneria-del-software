package it.polimi.ingsw.model.cards;

import it.polimi.ingsw.model.cards.character.InventorCard;
import it.polimi.ingsw.model.cards.visitors.character.CharacterCardVisitor;

import java.util.List;

/**
 * Class defining the character card
 */
public abstract class CharacterCard extends TribeCard {
    private final int playersNumber;

    /**
     * Class constructor
     *
     * @param era           Era to which the card belongs
     * @param id            ID of the card
     * @param playersNumber the minimum number of players this card can be played with
     */
    public CharacterCard(int era, String id, int playersNumber) {
        super(era, id);
        this.playersNumber = playersNumber;
    }

    /**
     * @return the minimum number of players this card can be played with
     */
    public int getPlayersNumber() {
        return playersNumber;
    }

    /**
     * @return a list containing this card instance, allowing for polymorphic treatment of character cards
     * in contexts where a collection of character cards is expected.
     */
    @Override
    public List<CharacterCard> asCharacter() {
        return List.of(this);
    }

    //methods for derived classes

    /**
     * @return the number of shaman icons present on this card, defaulting to 0 for cards without shaman icons
     */
    public int getShamanIcons() {
        return 0;
    }

    /**
     * @return the type of invention icon present on this card, defaulting to null for cards without invention icons
     */
    public InventorCard.InventorIconType getInventionIcon() {
        return null;
    }

    /**
     * @param visitor the visitor instance implementing the operation to be performed on this card
     * @return the result of the visitor's operation on this card, allowing for double dispatch
     */
    public abstract void accept(CharacterCardVisitor visitor);
}