package it.polimi.ingsw.Client;

import it.polimi.ingsw.Network.common.packets.Packet;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Lightweight event bus used by the TUI to publish and consume {@link TuiEvent}s.
 * <p>
 * Internally backed by a blocking queue; producers call {@link #post}
 * to enqueue events and the TUI main loop calls {@link #take} to retrieve
 * them in FIFO order.
 */
public class EventBus {
    private final BlockingQueue<Packet> queue = new LinkedBlockingQueue<>();

    public void post(Packet packet) {
        queue.offer(packet);
    }

    public Packet take() throws InterruptedException {
        return queue.take();
    }
}
