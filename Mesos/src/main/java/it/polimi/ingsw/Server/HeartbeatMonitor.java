package it.polimi.ingsw.Server;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class HeartbeatMonitor
{
	private static final int PING_INTERVAL_MS=5000;
	private static final int TIMEOUT=2;

	private final String playerID;
	private final ConnectionInterface connection;

	public HeartbeatMonitor(String playerID, ConnectionInterface connection)
	{
		this.connection=connection;
		this.playerID=playerID;
	}

	public void start()
	{
		ExecutorService executor=Executors.newSingleThreadExecutor();

		new Thread(() -> {
			try
			{
				while(true)
				{
					Thread.sleep(PING_INTERVAL_MS);
					connection.send("PING");

					Future<Object> future=executor.submit(() -> connection.recieve());
					Object response=future.get(TIMEOUT, TimeUnit.SECONDS);

					if(!response.equals("PONG"))
						throw new Exception("");
				}
			}
			catch(Exception e)
			{
				throw new RuntimeException(e);
			}
		}).start();
	}
}