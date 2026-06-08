package it.polimi.ingsw.Model.Cards.Event;

import it.polimi.ingsw.Model.Cards.EventCard;
import it.polimi.ingsw.Model.Cards.Visitors.Character.GathererCollector;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;

/**
 * Class defining the Sustenance Event Card
 */
public class SustenanceEventCard extends EventCard {

    private final int penaltyPerUnfed;

	/**
	 * Class constructor
	 * @param era Era to which the card belongs
	 * @param id ID of the card
	 * @param isFinal ID {@code True}, the card is a final event
	 * @param penaltyPerUnfed Penalty inflicted from the event
	 */
    public SustenanceEventCard(int era, String id, boolean isFinal, int penaltyPerUnfed) {
        super(era, id, isFinal);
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

            if (!p.connected)
                continue;

			p.getBuildings().forEach(b -> b.getEffect().onEvent(this, p));

            int characters = p.getTribe().getCharacters().size();
            int discount = p.countCharacter(new GathererCollector())*3+p.getSustenanceDiscount();

            int requiredFood = Math.max(0, characters - discount);
            int paid = p.spendFoodUpTo(requiredFood);
            int unfed = requiredFood-paid;

            if(unfed > 0)
				p.losePrestige(unfed * penaltyPerUnfed);

			//flag reset
			p.setSustenanceDiscount(0);
        }
    }

	@Override
	public boolean isSustenance() {return true;}

	@Override
	public String toString()
	{
		return "EVENT, sustenance: you have to pay food for every character in your tribe. If you don't have enough food, you will pay "+penaltyPerUnfed+" PP for each unfed character.";
	}
}
