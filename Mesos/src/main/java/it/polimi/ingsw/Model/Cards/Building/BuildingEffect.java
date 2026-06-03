package it.polimi.ingsw.Model.Cards.Building;

import java.util.List;

import it.polimi.ingsw.DTOs.OfferCardDTO;
import it.polimi.ingsw.Model.Cards.CharacterCard;
import it.polimi.ingsw.Model.Cards.Event.CavePaintingEventCard;
import it.polimi.ingsw.Model.Cards.Event.HuntEventCard;
import it.polimi.ingsw.Model.Cards.Event.ShamanRitualEventCard;
import it.polimi.ingsw.Model.Cards.Event.SustenanceEventCard;
import it.polimi.ingsw.View.GUI.GUICommons;
import it.polimi.ingsw.Model.Player;

//strategy pattern
public interface BuildingEffect
{
	default void onAcquire(Player player) {}

	default void onEvent(CavePaintingEventCard card, Player player) {}
	default void onEvent(HuntEventCard card, Player player) {}
	default void onEvent(ShamanRitualEventCard card, Player player) {}
	default void onEvent(SustenanceEventCard card, Player player) {}

	default void onCharacterAdded(Player player, CharacterCard card) {}
	default void onEndGame(Player player) {}
	default OfferCardDTO onEndRound() {return null;}
	default void onEndTurn(Player player,boolean hasFoodBonus) {}

	default List<String> getTexturePaths() {
		return List.of(GUICommons.url("proprietary/cards_details/building_%s.png", getClass().getSimpleName().toLowerCase()));
	}
}