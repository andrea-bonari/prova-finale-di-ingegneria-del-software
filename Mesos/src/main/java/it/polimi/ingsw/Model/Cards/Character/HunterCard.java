package it.polimi.ingsw.Model.Cards.Character;

import it.polimi.ingsw.Model.Cards.*;
import it.polimi.ingsw.Model.Cards.Visitors.Character.CharacterCardVisitor;
import it.polimi.ingsw.Model.Cards.Visitors.Character.HunterCollector;
import it.polimi.ingsw.Model.Player;

public class HunterCard extends CharacterCard
{
	private final boolean hasImmediateFoodBonus;

	public HunterCard(int era, String id, int playersNumber, boolean hasImmediateFoodBonus)
	{
		super(era, id, playersNumber);
		this.hasImmediateFoodBonus=hasImmediateFoodBonus;
	}
	
	@Override
	public void onAcquire(Player player)
	{
		if(hasImmediateFoodBonus)
		{
			int food=player.countCharacter(new HunterCollector());
			player.addFood(food);
		}
	}

	@Override
	public String toString()
	{
		return super.toString()+(hasImmediateFoodBonus?", has immediate food.":".");
	}

    @Override
    public void accept(CharacterCardVisitor visitor) {
        visitor.visit(this);
    }
}