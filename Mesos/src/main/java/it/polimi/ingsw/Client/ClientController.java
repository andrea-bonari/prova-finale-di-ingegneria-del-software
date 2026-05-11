package it.polimi.ingsw.Client;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.View.ViewInterface;

/**
 * Act as the intermediary between the view and the server connection.<p>
 * It is responsible for:
 * <ul>
 *     <li>Managing the communication with the server</li>
 *     <li>Receiving messages from the server and forwarding them to the view</li>
 *     <li>Sending user-generated responses back to the server</li>
 *     <li>Handling connection lifecycle and shutdown</li>
 * </ul>
 */
public class ClientController
{
	private final ClientConnection connection;
	private final ViewInterface view;

	private volatile boolean running=false;

	public ClientController(ClientConnection connection, ViewInterface view)
	{
		this.connection=connection;
		this.view=view;
		this.view.setController(this);
	}

	/**
	 * Start the client controller.<p>
	 * This method initializes the listening thread that continuously receive message from the server.
	 */
	public void start()
	{
		running=true;
		startServerListener();
	}

	/**
	 * Starts a background thread that listens for incoming messages from the server.<p>
	 * In case of errors, the controller notifies the view and shuts down the client.
	 */
	private void startServerListener()
	{
		new Thread(() -> {
			while(running)
			{
				try
				{
					Object msg=connection.recieve();

					if(msg.equals("PING"))
						handlePing();
					else
						view.update((GameDTO)msg);
				}
				catch(Exception e)
				{
					view.showError(e.getMessage());
					shutdown();
				}
			}
		}).start();
	}

	/**
	 * Stops the client controller and closes the connection to the server.<p>
	 * This method ensures that the listening loop terminates and notifies the view about the disconnect.
	 */
	private void shutdown()
	{
		running=false;
		connection.close();
		view.showMessage("Disconnected from the server.");
	}

	/**
	 * Sends a response object to the server.
	 * @param response the object to be sent to the server
	 */
	public void send(Object response)
	{
		try
		{
			connection.send(response);
		}
		catch(Exception e)
		{
			view.showError("Fail to send message: "+e.getMessage());
		}
	}

	private void handlePing()
	{
		new Thread(() -> {
			try
			{
				connection.send("PONG");
			}
			catch(Exception e)
			{
				shutdown();
			}
		}).start();
	}
}