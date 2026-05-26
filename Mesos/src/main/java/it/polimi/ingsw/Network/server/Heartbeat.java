package it.polimi.ingsw.Network.server;

public class Heartbeat implements Runnable {

    private final int TIMEOUT = 30000; // 30 Seconds timeout
    private final int PERIOD = 5000; // Time period
    private Runnable onTimeout;
    private volatile long lastHeartbeat = System.currentTimeMillis();

    public Heartbeat(Runnable onTimeout) {
        this.onTimeout = onTimeout;
    }

    private void recondPong() {
        lastHeartbeat = System.currentTimeMillis();
    }

    private void checkHeartbeat() {
        if (System.currentTimeMillis() - lastHeartbeat > TIMEOUT) {
            onTimeout.run();
        }

    }

    public void run() {
        System.out.println("Running Heartbeat");

        try {
            while (true) {
                this.checkHeartbeat();
                this.recondPong();
                Thread.sleep(PERIOD);
            }

        } catch (InterruptedException e) {
            System.out.println("Stopping Heartbeat");
        }
    }
}