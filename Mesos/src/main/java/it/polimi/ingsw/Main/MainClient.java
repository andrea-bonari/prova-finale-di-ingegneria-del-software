package it.polimi.ingsw.Main;

import it.polimi.ingsw.Client.ClientConfig;
import it.polimi.ingsw.Network.client.Session;
import it.polimi.ingsw.Network.client.SessionFactory;
import it.polimi.ingsw.Network.common.packets.Packet;
import it.polimi.ingsw.View.ViewInterface;
import it.polimi.ingsw.View.TUI.TUI;

import java.io.IOException;
import java.util.function.Consumer;

public class MainClient
{
	public static void main(String[] args) throws IOException
	{
		ClientConfig config;
		Session serverSession = null;

		try
		{
			config=parseArgs(args);
		}
		catch(IllegalArgumentException e)
		{
			System.err.println("[ERROR] "+e.getMessage());
			printHelp();
			System.exit(1);
			return;
		}

		System.out.println("Starting client with: "+config);

		ViewInterface view = switch (config.UI) {
			case "tui" -> new TUI();
			case "gui" -> /* REPLACE WHEN GUI IS IMPLEMENTED */ new TUI();
			default -> throw new IllegalStateException("Unexpected UI type: " + config.UI);
		};

		Consumer<Packet> packetHandler = packet -> {
			try {
				synchronized (view) {
					packet.execute(view);
				}
			} catch (Exception e) {
				System.err.println("[ERROR] Failed to execute packet: " + e.getMessage());
			}
		};

		boolean retry = false;
		while(serverSession == null) {
			String username = view.requirePlayerUsername(retry);

			try {
				serverSession = switch (config.connectionType) {
					case "socket" -> SessionFactory.createSocketSession(config.host, config.port, username, packetHandler);
					case "rmi" -> SessionFactory.createRMISession(config.host, config.port, username, packetHandler);
					default -> throw new IllegalStateException("Unexpected connection type: " + config.connectionType);
				};
			} catch (Exception e) {
				System.err.println("[ERROR] Failed to connect to server: " + e.getMessage());
			}

			retry = true;
		}

		view.setController(serverSession);
		view.start();
	}

	private static ClientConfig parseArgs(String[] args)
	{
		String connectionType="socket";
		String host="127.0.0.1";
		int port=56789;
		String UI="tui";

		for(int i=0; i<args.length; i++)
		{
			switch(args[i])
			{
				case "--connection":
				{
					requireNextArg(args, i, "--connection");
					String connVal=args[++i].toLowerCase();
					connectionType=switch(connVal)
					{
						case "socket" -> "socket";
						case "rmi" -> "rmi";
						default -> throw new IllegalArgumentException("Invalid connection type: "+connVal);
					};
					break;
				}
				case "--host":
				{
					requireNextArg(args, i, "--host");
					host=args[++i];
					break;
				}
				case "--port":
				{
					requireNextArg(args, i, "--port");

					try
					{
						port=Integer.parseInt(args[++i]);
						if(port<49152 || port>65535)
							throw new IllegalArgumentException("Port must be between 49152 and 65535.");
					}
					catch(NumberFormatException e)
					{
						throw new IllegalArgumentException("Invalid port value. Must be an integer.");
					}
					break;
				}
				case "--gui":
				{
					UI="gui";
					break;
				}
				case "--tui":
				{
					UI="tui";
					break;
				}
				case "-h":
				case "--help":
				{
					printHelp();
					System.exit(0);
				}
				default: throw new IllegalArgumentException("Unknown argument: "+args[i]);
			}
		}

		return new ClientConfig(connectionType, host, port, UI);
	}

	private static void requireNextArg(String[] args, int i, String flag)
	{
		if(i+1>=args.length)
			throw new IllegalArgumentException("Flag\""+flag+"\" requires a value.");
	}

	private static void printHelp()
	{
		System.out.println("""
				Usage options:
					--connection <socket|rmi> 	(default: socket)
					--host <ip> 			(default: 127.0.0.1)
					--port <port>			(default: 56789)
					--tui				(default)
					--gui
					--help, -h			Show this help
				
				Example:
					java ClientMain --connection rmi --host 192.168.1.10 --port 56000 --gui
				""");
	}
}
