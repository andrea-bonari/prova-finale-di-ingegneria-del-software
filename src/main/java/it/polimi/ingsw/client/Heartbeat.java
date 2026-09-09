package it.polimi.ingsw.client;

/**
 * Periodically checks the connection health using a heartbeat mechanism.<p>
 * This class run in a dedicate thread and verifies whether a valid heartbeat
 * has been received within a configured timeout.
 * If no heartbeat is detected within the timeout window, the provided
 * {@link #onTimeout} action is executed.<p>
 * The checker runs at a fixed interval defined by {@link #PERIOD}.
 */
public class Heartbeat implements Runnable {

    private final int TIMEOUT = 15000; // 30 Seconds timeout
    private final int PERIOD = 5000; // Time period
    private Runnable onTimeout;
    private volatile long lastHeartbeat = System.currentTimeMillis();

    /**
     * Class Constructor
     *
     * @param onTimeout Action to execute when the heartbeat timeout is exceeded.
     */
    public Heartbeat(Runnable onTimeout) {
        this.onTimeout = onTimeout;
    }

    /**
     * Updates the timestamp of the last received heartbeat.
     * Should be called whenever a valid "pong" message is received from the server.
     */
    private void recordPong() {
        lastHeartbeat = System.currentTimeMillis();
    }

    /**
     * Checks whether the heartbeat timeout has been exceeded.
     * If so, triggers the {@link #onTimeout} action.
     */
    private void checkHeartbeat() {
        if (System.currentTimeMillis() - lastHeartbeat > TIMEOUT) {
            onTimeout.run();
        }

    }

    /**
     * Run the heartbeat monitoring loop.<p>
     * Continuously checks for the timeout conditions at fixed intervals.
     * The loop terminates when the thread is interrupted.
     */
    public void run() {
        try {
            while (true) {
                this.checkHeartbeat();
                this.recordPong();
                Thread.sleep(PERIOD);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}