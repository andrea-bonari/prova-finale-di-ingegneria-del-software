package it.polimi.ingsw.exceptions;

/**
 * Thrown when a player tries to place a totem on a path slot that is already occupied.
 */
public class SlotAlreadyOccupiedException extends RuntimeException {
    /**
     * Class Constructor
     *
     * @param message the message to be shown when the exception is thrown.
     */
    public SlotAlreadyOccupiedException(String message) {
        super(message);
    }

    /**
     * Class Constructor
     *
     * @param slot the slot number that is already occupied.
     */
    public SlotAlreadyOccupiedException(int slot) {
        super("Slot " + slot + " is already occupied.");
    }
}