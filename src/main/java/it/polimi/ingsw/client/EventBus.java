package it.polimi.ingsw.client;

import it.polimi.ingsw.network.common.packets.Packet;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Lightweight event bus used by the TUI to publish and consume {@link Packet}s.
 * <p>
 * Internally backed by a blocking queue; producers call {@link #post}
 * to enqueue events and the TUI main loop calls {@link #take} to retrieve
 * them in FIFO order.
 */
public class EventBus {
    private final BlockingQueue<Packet> queue = new LinkedBlockingQueue<>();

    /**
     * Posts a packet to the event bus.
     *
     * @param packet the packet to post
     */
    public void post(Packet packet) {
        queue.offer(packet);
    }

    /**
     * Takes a packet from the event bus.
     *
     * @return the packet taken
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    public Packet take() throws InterruptedException {
        return queue.take();
    }
}
