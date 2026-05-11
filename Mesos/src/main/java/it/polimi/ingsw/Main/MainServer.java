package it.polimi.ingsw.Main;

import it.polimi.ingsw.Server.Server;
import it.polimi.ingsw.Utils.DebugLog;

public class MainServer
{
	private static final int RMI_PORT=1234;
	private static final String RMI_STUB_NAME="MesosServer";

	public static void main(String[] args)
	{
		DebugLog.log(DebugLog.LogLevel.INFO, "Server starting...");
		Server s=new Server();

		DebugLog.log(DebugLog.LogLevel.INFO, "Server is ready. Waiting for connections");
		s.start();
	}
}