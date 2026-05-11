package it.polimi.ingsw.View.TUI;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class EventBus {
    private final BlockingQueue<TuiEvent> queue = new LinkedBlockingQueue<>();

    public void post(TuiEvent event) {
        queue.offer(event);
    }

    public TuiEvent take() throws InterruptedException {
        return queue.take();
    }
}
