package it.polimi.ingsw.Model.Cards.Event;

import it.polimi.ingsw.Model.Cards.EventCard;
import it.polimi.ingsw.Model.Enums.EventType;


/**
 * Class defining the Sustenance Event Card
 */
public class SustenanceEventCard extends EventCard {

    private final int penaltyPerUnfed;

    public SustenanceEventCard(int era, int penaltyPerUnfed) {
        super(era, EventType.SUSTENANCE, "Sustenance");
        this.penaltyPerUnfed = penaltyPerUnfed;
    }

    public int getPenaltyPerUnfed() { return penaltyPerUnfed; }


    /**
     * Method to resolve the event
     * @param game Reference to the given game
     */
    @Override
    public void resolve(Game game) {
        for(Player p : game.getPlayers())
        {
            int characters = p.getTribe().getCharacters().size();
            int discount = p.countCharacter(CharacterType.GATHERER)*3;

            discount += p.getBuildings().stream()
                    .map(BuildingCard::getEffect)
                    .filter(b -> b instanceof SustenaceEventEffect)
                    .mapToInt(b -> b.onSustenanceEvent(p))
                    .sum();

            int requiredFood = Math.max(0, characters - discount);
            int paid = p.spendFoodUpTo(requiredFood);
            int unfed = requiredFood-paid;

            if(unfed > 0) p.losePrestige(unfed * penaltyPerUnfed);
        }
    }

}
