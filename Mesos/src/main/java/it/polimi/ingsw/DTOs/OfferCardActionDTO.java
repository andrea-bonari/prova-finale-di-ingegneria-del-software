package it.polimi.ingsw.DTOs;

import it.polimi.ingsw.Model.Cards.OfferCard;

/**
 * Data Transfer Object representing the {@link OfferCard} actions
 * to be resolved by the player.<p>
 * Carries the number of cards the player may pick from each row of the board.
 * A value of 0 means no selection is required for that row.
 * @param upperAmount the number of cards selectable from the upper row
 * @param lowerAmount the number of cards selectable from the lower row
 */
public record OfferCardActionDTO(int upperAmount, int lowerAmount) {}