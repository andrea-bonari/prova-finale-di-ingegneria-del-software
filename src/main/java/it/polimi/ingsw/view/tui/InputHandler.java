package it.polimi.ingsw.view.tui;

import it.polimi.ingsw.dtos.GameDTO;
import it.polimi.ingsw.dtos.OfferCardDTO;
import it.polimi.ingsw.exceptions.InvalidCardSelectionException;
import it.polimi.ingsw.exceptions.NotEnoughFoodException;
import it.polimi.ingsw.model.cards.Card;
import it.polimi.ingsw.model.cards.TribeCard;
import it.polimi.ingsw.model.Player;
import it.polimi.ingsw.utils.InputValidator;

import java.util.*;

/**
 * Handles all console input reading for the TUI.<p>
 * This class know nothing about networking on rendering: it read raw input
 * from {@link Scanner}, validates it and returns typed results.
 * Error message are delegating to {@link TUIRenderer} so that formatting stays centralised.
 */
public class InputHandler {
    private final Scanner scanner;
    private final TUIRenderer renderer;
    private Player me;
    private HashMap<String, Card> cards;

    /**
     * Constructs a new InputHandler with the provided scanner and renderer.
     *
     * @param scanner  the Scanner instance for reading console input
     * @param renderer the TUIRenderer instance for displaying prompts and error messages
     */
    public InputHandler(Scanner scanner, TUIRenderer renderer) {
        this.scanner = scanner;
        this.renderer = renderer;
    }

    /**
     * Sets the contextual game dependencies needed to validate specific input steps.
     *
     * @param me    the local player instance representing the user
     * @param cards the complete registry mapping card IDs to {@link Card} objects
     */
    public void setDependencies(Player me, HashMap<String, Card> cards) {
        this.me = me;
        this.cards = cards;
    }

    //GENERIC INPUT

    /**
     * Blocks until the user types exactly one character that belongs to {@code valid}.
     *
     * @param valid list of valid characters
     * @return the chosen character
     */
    public char readValidChar(List<Character> valid) {
        renderer.showPrompt();
        while (true) {
            String line = scanner.nextLine().trim();
            if (line.length() == 1 && valid.contains(line.charAt(0)))
                return line.charAt(0);

            renderer.showInvalidInput();
        }
    }

    /**
     * Reads a non-blank line, re-prompting on empty input.
     *
     * @param errorMessage message to display if input is empty
     * @return the non-blank string entered by the user
     */
    public String readNonBlankLine(String errorMessage) {
        while (true) {
            renderer.showPrompt();
            String line = scanner.nextLine().trim();

            if (!line.isEmpty())
                return line;

            renderer.showError(errorMessage);
        }
    }

    /**
     * Blocks until the user presses Enter.
     */
    public void readReturn() {
        renderer.showPrompt();
        scanner.nextLine();
    }

    //DOMAIN SPECIFIC INPUT

    /**
     * Asks the player to choose a free path card and returns its ID character.
     *
     * @param state actual state of the game
     * @return the character chose
     */
    public char readTotemPlacement(GameDTO state) {
        List<OfferCardDTO> freeCards = state.path().stream()
                .filter(p -> p.occupantID() == null)
                .toList();

        List<Character> validIDs = freeCards.stream()
                .map(OfferCardDTO::id)
                .toList();

        renderer.showPathCardsPrompt(freeCards, state);
        return readValidChar(validIDs);
    }

    /**
     * Asks a player to choose cards from the upper/lower row.
     *
     * @param state  current game state (used to read the rows)
     * @param amount how many cards must be picked from the rows, index 0: upper, index 1: lower
     * @return the list of chosen card IDs
     */
    public List<String> readCardPicks(GameDTO state, int[] amount) {
        Map<Integer, String> pickableUpper = buildPickable(state.upperRow(), amount[0] > 0);
        Map<Integer, String> pickableLower = buildPickable(state.lowerRow(), amount[1] > 0);

        renderer.showPickCardsPrompt(amount[0], amount[1]);

        return pickCards(pickableUpper, pickableLower, amount[0], amount[1]);
    }

    /**
     * Interactive loop that collects the exact number of cards requested.
     *
     * @param upperRow    map of available of upper row positions to card IDs
     * @param lowerRow    map of available of lower row positions to card IDs
     * @param upperAmount exact number of cards required from the upper row
     * @param lowerAmount exact number of cards required from the lower row
     * @return a list containing the chosen card IDs
     */
    private List<String> pickCards(Map<Integer, String> upperRow, Map<Integer, String> lowerRow, int upperAmount, int lowerAmount) {
        List<String> chosen = new ArrayList<>();
        int pickedUpper = 0, pickedLower = 0;

        while (pickedUpper < upperAmount || pickedLower < lowerAmount) {
            renderer.showPickRowPrompt(pickedUpper < upperAmount, pickedLower < lowerAmount);

            String[] parts = scanner.nextLine().trim().split(" ");
            if (parts.length != 2) {
                renderer.showError("Format: <u/l> <position> e.g. 'u 2'");
                continue;
            }

            String row = parts[0];
            int index;

            try {
                index = Integer.parseInt(parts[1]);
            } catch (NumberFormatException e) {
                renderer.showError("Invalid input format!");
                continue;
            }

            switch (row.toUpperCase()) {
                case "U" -> {
                    if (pickedUpper >= upperAmount) renderer.showError("No more cards to pick from upper row.");
                    else if (!upperRow.containsKey(index)) renderer.showError("Invalid upper position.");
                    else {
                        Card card = cards.get(upperRow.get(index));

                        if (isValidCard(card)) {
                            me.addToTribe((TribeCard) card);
                            chosen.add(upperRow.get(index));
                            upperRow.remove(index);
                            pickedUpper++;
                        }
                    }
                }
                case "L" -> {
                    if (pickedLower >= lowerAmount) renderer.showError("No more cards to pick from lower row.");
                    else if (!lowerRow.containsKey(index)) renderer.showError("Invalid lower position.");
                    else {
                        Card card = cards.get(lowerRow.get(index));

                        if (isValidCard(card)) {
                            me.addToTribe((TribeCard) card);
                            chosen.add(lowerRow.get(index));
                            lowerRow.remove(index);
                            pickedLower++;
                        }
                    }
                }
                default -> renderer.showError("Row must be 'u' or 'l'.");
            }
        }

        return chosen;
    }

    //HELPERS

    /**
     * Builds a position->id map for one row, excluding event cards.
     *
     * @param row    the row to use
     * @param active checks if this row is currently pickable
     * @return a map built on the row card, an empty map if {@code active} is false
     */
    private Map<Integer, String> buildPickable(List<String> row, boolean active) {
        if (!active) return Collections.emptyMap();

        Map<Integer, String> map = new LinkedHashMap<>();
        for (int i = 0; i < row.size(); i++)
            map.put(i + 1, row.get(i));

        return map;
    }

    /**
     * Validates whether a specific card can be selected by the player based on game rules.
     *
     * @param card the Card entry to validate
     * @return {@code true} if the card is eligible for selection, false otherwise
     */
    public boolean isValidCard(Card card) {
        try {
            InputValidator.validate(me, card);
            return true;
        } catch (InvalidCardSelectionException _) {
            renderer.showError("You can't pick an event card.");
        } catch (NotEnoughFoodException _) {
            renderer.showError("You don't have enough food to buy this building.");
        }

        return false;
    }
}