package it.polimi.ingsw.Model.Cards.Visitors.Character;

import it.polimi.ingsw.Model.Cards.Character.*;
import it.polimi.ingsw.Model.Cards.CharacterCard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * Abstract visitor that collect all {@link CharacterCard}s of a specific type.<p>
 * Concrete subclasses override the corresponding {@code visit(...)} method
 * and add matching override the corresponding {@link #collected} list.<p>
 * The class also provides the {@link #ALL} registry, containing suppliers for
 * every available collector implementation.
 */
public abstract class CharacterTypeCollector implements CharacterCardVisitor
{
	public static final List<Supplier<CharacterTypeCollector>> ALL=List.of(
			ArtistCollector::new,
			BuilderCollector::new,
			GathererCollector::new,
			HunterCollector::new,
			InventorCollector::new,
			ShamanCollector::new
	);

	protected final List<CharacterCard> collected = new ArrayList<>();

	public List<CharacterCard> getCollected()
	{
		return Collections.unmodifiableList(collected);
	}

	@Override public void visit(HunterCard c) {}
	@Override public void visit(ShamanCard c) {}
	@Override public void visit(ArtistCard c) {}
	@Override public void visit(BuilderCard c) {}
	@Override public void visit(InventorCard c) {}
	@Override public void visit(GathererCard c) {}
}