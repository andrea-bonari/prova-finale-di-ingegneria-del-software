package it.polimi.ingsw.Model.Cards.Event;

/**
 * Visitor pattern Interface to inspect Event cards
 */
public interface EventCardVisitor
{
	void visit(CavePaintingEventCard card);
	void visit(HuntEventCard card);
	void visit(ShamanRitualEventCard card);
	void visit(SustenanceEventCard card);
}