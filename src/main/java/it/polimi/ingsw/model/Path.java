package it.polimi.ingsw.model;

import it.polimi.ingsw.model.cards.OfferCard;

import java.util.List;

/**
 * Represents the ordered path of {@link OfferCard}s available during the game round.<p>
 * The path is filtered based on the number of players and sorted by card identifier.
 * It is used to determine player turn order and access specific offer cards.
 */
public class Path {
    private final List<OfferCard> path;

    /**
     * Constructs a path from a list of offer cards, filtering and sorting them.<p>
     * Only cards that are valid for the given number of players are included.
     * The resulting list is sorted by card identifier.
     *
     * @param path          the list of offer cards
     * @param playersNumber the number of player in the game
     */
    public Path(List<OfferCard> path, int playersNumber) {
        if (playersNumber < 2 || playersNumber > 5)
            throw new IllegalArgumentException("Players number must be between 2 and 5");

        this.path = path.stream()
                .filter(c -> c.getPlayersNumber() <= playersNumber)
                .sorted((a, b) -> Character.compare(a.getId(), b.getId()))
                .toList();
    }

    /**
     * Returns the turn order of players based on the occupied offer cards.<p>
     * Only players who have placed a totem on a card are included, in the order of the path.
     *
     * @return a list of players representing the turn order
     */
    public List<Player> getTurnOrder() {
        return path.stream()
                .filter(OfferCard::isOccupied)
                .map(OfferCard::getOccupant)
                .filter(p -> p.connected)
                .toList();
    }

    /**
     * Return the first occupied offer card in the path.
     *
     * @return the first occupied card, of {@code null} if none are occupied
     */
    public OfferCard getFirstOccupiedCard() {
        return path.stream()
                .filter(OfferCard::isOccupied)
                .findFirst()
                .orElse(null);
    }

    /**
     * @return the list of offer cards in the path, filtered and sorted by identifier
     */
    public List<OfferCard> getPath() {
        return path;
    }

    /**
     * Return the offer card at the specified index.
     *
     * @param index the position in the path
     * @return the offer card at the given index
     * @throws IndexOutOfBoundsException if the index is out of range
     */
    public OfferCard getAt(int index) {
        return path.get(index);
    }

    /**
     * Places the player's totem on the offer card at the specified index.
     *
     * @param player the player placing totem
     * @param pathID the id of the offer card in the path
     * @throws IndexOutOfBoundsException if the index is invalid
     * @throws IllegalStateException     if the card is already occupied
     */
    public void placeTotem(Player player, char pathID) {
        OfferCard card = path.stream()
                .filter(c -> c.getId() == pathID)
                .findFirst()
                .orElseThrow(() -> new IndexOutOfBoundsException(""));

        card.placeTotem(player);
    }

    /**
     * Remove the player's totem from his offer card.
     *
     * @param player the player's totem
     */
    public void removeTotem(Player player) {
        for (OfferCard oc : path)
            if (oc.getOccupant() != null && oc.getOccupant().equals(player)) {
                oc.removeTotem();
                break;
            }
    }

    /**
     * Returns the offer card currently occupied by the given player.
     *
     * @param player the player whose offer card is being retrieved
     * @return the {@link OfferCard} occupied by the player, or {@code null} if the player isn't on the path
     */
    public OfferCard getOfferCard(Player player) {
        for (OfferCard oc : path)
            if (oc.getOccupant() != null && oc.getOccupant().equals(player))
                return oc;

        return null;
    }
}