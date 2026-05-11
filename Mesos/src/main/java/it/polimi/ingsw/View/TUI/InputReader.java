package it.polimi.ingsw.View.TUI;

import java.util.Scanner;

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
