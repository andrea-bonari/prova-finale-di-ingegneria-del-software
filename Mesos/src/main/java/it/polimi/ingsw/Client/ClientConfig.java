package it.polimi.ingsw.Client;

public class ClientConfig
{
	public final String connectionType;
	public final String host;
	public final int port;
	public final String UI;

	public ClientConfig(String connectionType, String host, int port, String UI)
	{
		this.connectionType=connectionType;
		this.host=host;
		this.port=port;
		this.UI=UI;
	}

	@Override
	public String toString()
	{
		return String.format("Client config {connection=%s, host=%s, port=%d, UI=%s}", connectionType, host, port, UI);
	}
}
