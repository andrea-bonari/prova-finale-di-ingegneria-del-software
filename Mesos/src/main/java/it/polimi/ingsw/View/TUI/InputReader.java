package it.polimi.ingsw.View.TUI;

import java.util.Scanner;

/**
 * Reads user input from standard input and posts {@link TuiEvent.UserInput}
 * events to the provided {@link EventBus}.
 * <p>
 * Runs a background daemon thread that reads lines and forwards them to the
 * bus so the TUI can react asynchronously to user commands.
 */
public class InputReader {
    private static final Scanner SCANNER = new Scanner(System.in);

    public InputReader(EventBus bus) {
        Thread t = new Thread(() -> {
            while (SCANNER.hasNextLine()) {
                bus.post(new TuiEvent.UserInput(SCANNER.nextLine()));
            }
        });
        
        t.setDaemon(true);
        t.start();
    }
}
