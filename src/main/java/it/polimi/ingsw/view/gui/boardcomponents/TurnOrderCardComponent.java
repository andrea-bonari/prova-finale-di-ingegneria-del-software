package it.polimi.ingsw.view.gui.boardcomponents;

import java.util.List;
import java.util.stream.Collectors;

import it.polimi.ingsw.view.gui.utils.Constants;
import it.polimi.ingsw.view.gui.utils.GUICommons;
import it.polimi.ingsw.view.gui.utils.Vector2;

public class TurnOrderCardComponent extends CardComponent {

    private List<Vector2> relativePositions;

    private final static double xCord = 345 / Constants.TurnOrderCardSize.x();

    public TurnOrderCardComponent(String imagePath, double size, int playerCount) {
        super(imagePath, size, false, null);

        List<Integer> yPositions = switch (playerCount) {
            case 2 -> List.of(320, 490);
            case 3 -> List.of(280, 450, 620);
            case 4 -> List.of(240, 410, 580, 750);
            case 5 -> List.of(170, 340, 510, 680, 850);
            default -> throw new IllegalArgumentException("Invalid player count: " + playerCount);
        };

        relativePositions = yPositions.stream()
                .map(y -> y / Constants.TurnOrderCardSize.y())
                .map(y -> new Vector2(xCord, y)).collect(Collectors.toList());
    }

    public List<Vector2> getAbsolutePositions() {
        // get absolute current position
        Vector2 currentPosition = GUICommons.getAbsoluteLocation(this);
        Vector2 currentSize = new Vector2((int) getPrefWidth(), (int) getPrefHeight());

        return relativePositions.stream()
                .map(pos -> pos.linearCombination(currentPosition, currentSize))
                .collect(Collectors.toList());
    }
}
