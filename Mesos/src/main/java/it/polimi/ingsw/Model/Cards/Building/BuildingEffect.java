package it.polimi.ingsw.Model.Cards.Building;

import it.polimi.ingsw.Model.Cards.CharacterCard;
import it.polimi.ingsw.Enums.EventType;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;

//strategy pattern
public interface BuildingEffect
{
	default void onAcquire(Player player) {}
	default void onEvent(EventType event, Player player) {}
	default void onCharacterAdded(Player player, CharacterCard card) {}
	default void onEndGame(Player player) {}
	default int onEndRound() {return 0;}
	default void onEndTurn(Player player, boolean lastSlot, boolean hasFoodBonus) {}
}