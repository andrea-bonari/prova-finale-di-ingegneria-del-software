package it.polimi.ingsw.dtos;

import it.polimi.ingsw.model.cards.OfferCard;

import java.io.Serializable;

/**
 * Data Transfer Object representing the {@link OfferCard}.<p>
 *
 * @param id          the card ID
 * @param occupantID  the ID of the player occupying the card, if {@code null} if unoccupied
 * @param foodAmount  the amount of food given to the player
 * @param upperAmount the number of cards selectable from the upper row
 * @param lowerAmount the number of cards selectable from the lower row
 */
public record OfferCardDTO(char id,
                           String occupantID,
                           int foodAmount,
                           int upperAmount,
                           int lowerAmount) implements Serializable {
}