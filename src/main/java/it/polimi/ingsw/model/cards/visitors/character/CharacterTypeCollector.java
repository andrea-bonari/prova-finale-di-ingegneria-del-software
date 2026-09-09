package it.polimi.ingsw.model.cards.visitors.character;

import it.polimi.ingsw.model.cards.character.*;
import it.polimi.ingsw.model.cards.CharacterCard;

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
public abstract class CharacterTypeCollector implements CharacterCardVisitor {
    public static final List<Supplier<CharacterTypeCollector>> ALL = List.of(
            ArtistCollector::new,
            BuilderCollector::new,
            GathererCollector::new,
            HunterCollector::new,
            InventorCollector::new,
            ShamanCollector::new
    );

    protected final List<CharacterCard> collected = new ArrayList<>();

    /**
     * @return an unmodifiable list of all collected {@link CharacterCard}s of the specific type.
     */
    public List<CharacterCard> getCollected() {
        return Collections.unmodifiableList(collected);
    }

    /**
     * @see it.polimi.ingsw.model.cards.visitors.character.CharacterCardVisitor#visit(it.polimi.ingsw.model.cards.character.HunterCard)
     */
    @Override
    public void visit(HunterCard c) {
    }

    /**
     * @see it.polimi.ingsw.model.cards.visitors.character.CharacterCardVisitor#visit(it.polimi.ingsw.model.cards.character.GathererCard)
     */
    @Override
    public void visit(ShamanCard c) {
    }

    /**
     * @see it.polimi.ingsw.model.cards.visitors.character.CharacterCardVisitor#visit(it.polimi.ingsw.model.cards.character.InventorCard)
     */
    @Override
    public void visit(ArtistCard c) {
    }

    /**
     * @see it.polimi.ingsw.model.cards.visitors.character.CharacterCardVisitor#visit(it.polimi.ingsw.model.cards.character.BuilderCard)
     */
    @Override
    public void visit(BuilderCard c) {
    }

    /**
     * @see it.polimi.ingsw.model.cards.visitors.character.CharacterCardVisitor#visit(it.polimi.ingsw.model.cards.character.InventorCard)
     */
    @Override
    public void visit(InventorCard c) {
    }

    /**
     * @see it.polimi.ingsw.model.cards.visitors.character.CharacterCardVisitor#visit(it.polimi.ingsw.model.cards.character.GathererCard)
     */
    @Override
    public void visit(GathererCard c) {
    }
}