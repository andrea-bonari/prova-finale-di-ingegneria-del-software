package it.polimi.ingsw.Controller;

import it.polimi.ingsw.Exceptions.*;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;

public class Controller
{
	private Game game;

	public Controller()
	{
		game=new Game();
	}

	public void addPlayer(Player player)
	{
		if(game.getPlayers().contains(player))
			throw new PlayerAlreadyInGameException();

		game.addPlayer(player);
	}


}