package it.polimi.ingsw.Model;

import it.polimi.ingsw.Enums.GameState;
import it.polimi.ingsw.Exceptions.*;
import it.polimi.ingsw.Model.Cards.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Game
{
	private final List<Player> players;
	private Board board;
	private TribeDeck tribeDeck;
	private Path path;
	private TurnOrderCard turnOrder;

	//game status variables
	private int currentEra;
	private int currentRound;
	private GameState currentState;
	private int currentPhase;

	public Game()
	{
		this.players=new ArrayList<>();
		this.currentEra=1;
		this.currentRound=1;
		this.currentState=GameState.SETUP;
		this.currentPhase=0;
	}

	//------------------COMMON METHODS------------------
	public void setCurrentState(GameState state) {this.currentState=state;}
	public void setCurrentPhase(int phase) {this.currentPhase=phase;}
	public GameState getCurrentState() {return currentState;}
	public int getCurrentPhase() {return currentPhase;}
	public List<Player> getPlayers() {return players;}
	public int getCurrentRound() {return currentRound;}
	public Board getBoard() {return board;}

	//------------------GAME STATE MANAGER------------------
	public void start()
	{
		checkState(GameState.SETUP);

		if(players.isEmpty())
			throw new IllegalStateException("Need players to start the game");

		if(players.size()<2 || players.size()>5)
			throw new InvalidPlayerCountException("Player number must be between 2 and 5");

		Collections.shuffle(players);

		this.board=new Board();
		this.tribeDeck=new TribeDeck(List.of(), players.size());
		this.path=new Path(List.of(), players.size());
		this.turnOrder=new TurnOrderCard(players);

		//fixed initial food (p.3/10 rulebook)
		int []initialFood={2, 3, 3, 4, 4};
		for(int i=0; i<players.size(); i++)
			players.get(i).addFood(initialFood[i]);

		//initial board setup
		for(int i=0; i<=players.size(); i++)
		{
			Card c=tribeDeck.draw();

			if(c!=null)
				if(c.isEvent())
				{
					board.addToUpperRow(c);
					i--;
				}
				else
					board.addToLowerRow(c);
		}

		refillUpperRow();
		tribeDeck.drawBuildings(1).forEach(board::addToUpperRow);
		this.currentState=GameState.PLAYING;
	}

	public void nextRound()
	{
		checkState(GameState.PLAYING);

		resolveEvents();
		board.discardLowerRowNoBuildings();
		board.moveToLowerRow();
		refillUpperRow();
		currentRound++;
	}

	public void end()
	{
		checkState(GameState.PLAYING);
		setCurrentState(GameState.END);

		resolveAllEvents();
		calculateFinalScore();
	}

	//------------------GAME STATE HELPERS------------------
	private void refillUpperRow()
	{
		int currentUpperRowSize=(int) board.getUpperRow().stream().filter(c -> !c.isBuilding()).count();

		for(int i=currentUpperRowSize; i<players.size()+4 && !tribeDeck.isEmpty(); i++)
		{
			Card c=tribeDeck.draw();
			board.addToUpperRow(c);

			if(c.getEra()!=currentEra)
				handleEraChange(c.getEra());
		}
	}

	private void handleEraChange(int newEra)
	{
		if(newEra==3)
			board.getLowerRow().removeIf(Card::isBuilding);

		List<Card> toMove=new ArrayList<>(board.getUpperRow().stream().filter(Card::isBuilding).toList());

		toMove.forEach(board::removeFromUpperRow);
		toMove.forEach(board::addToLowerRow);

		tribeDeck.drawBuildings(newEra).forEach(board::addToUpperRow);

		currentEra=newEra;
	}

	private void calculateFinalScore()
	{
		checkState(GameState.END);

		players.forEach(Player::calculateFinalScore);
	}

	public List<Player> getWinners()
	{
		checkState(GameState.END);

		int maxScore=players.stream()
							.mapToInt(Player::getPrestigePoint)
							.max()
							.orElse(0);

		List<Player> topPlayers=players.stream()
									   .filter(p -> p.getPrestigePoint()==maxScore)
									   .toList();

		if(topPlayers.size()==1)
			return topPlayers;

		int maxFood=topPlayers.stream()
							  .mapToInt(Player::getFood)
							  .max()
							  .orElse(0);

		return topPlayers.stream()
						 .filter(p -> p.getFood()==maxFood)
						 .toList();
	}

	//------------------EVENTS MANAGER------------------
	private void resolveEvents()
	{
		checkState(GameState.PLAYING);

		List<EventCard> sustenanceEvent=new ArrayList<>();
		List<EventCard> otherEvent=new ArrayList<>();

		for(Card c:board.getLowerRow())
			if(c.isEvent())
			{
				if(((EventCard)c).isSustenance()) sustenanceEvent.add((EventCard)c);
				else otherEvent.add((EventCard)c);
			}

		otherEvent.stream()
				.sorted(Comparator.comparing((EventCard e) -> e.getClass().getName()).thenComparingInt(Card::getEra))
				.forEach(e -> e.resolve(this));

		sustenanceEvent.stream()
				.sorted(Comparator.comparing((EventCard e) -> e.getClass().getName()).thenComparingInt(Card::getEra))
				.forEach(e -> e.resolve(this));
	}

	private void resolveAllEvents()
	{
		checkState(GameState.END);

		List<EventCard> sustenanceEvent=new ArrayList<>();
		List<EventCard> otherEvent=new ArrayList<>();
		List<Card> allEvents=new ArrayList<>();

		allEvents.addAll(board.getUpperRow());
		allEvents.addAll(board.getLowerRow());

		for(Card c:allEvents)
			if(c.isEvent())
			{
				if(((EventCard)c).isSustenance()) sustenanceEvent.add((EventCard)c);
				else otherEvent.add((EventCard)c);
			}

		otherEvent.stream()
				.sorted(Comparator.comparing((EventCard e) -> e.getClass().getName()).thenComparingInt(Card::getEra))
				.forEach(e -> e.resolve(this));

		sustenanceEvent.stream()
				.sorted(Comparator.comparing((EventCard e) -> e.getClass().getName()).thenComparingInt(Card::getEra))
				.forEach(e -> e.resolve(this));
	}

	//------------------PATH CARD MANAGER------------------
	public void executePathAction(OfferCard offerCard)
	{
		if(currentPhase!=1)
			throw new IllegalStateException("The game isn't in the correct phase");

		offerCard.instantFood();
	}

	public void completePathAction(OfferCard offerCard)
	{
		if(currentPhase!=1)
			throw new IllegalStateException("The game isn't in the correct phase");

		path.removeTotem(offerCard.getOccupant());
		turnOrder.placeTotem(offerCard.getOccupant());

		if(getTurnOrder().isEmpty())
			currentPhase=0;
	}

	public void takeFromUpperRow(Player player, int index)
	{
		checkState(GameState.PLAYING);

		List<Card> row=board.getUpperRow();

		if(index<0 || index>=row.size())
			throw new IndexOutOfBoundsException(index);

		Card c=row.get(index);

		if(c.isEvent())
			throw new InvalidCardSelectionException("You can't choose this card, is an event");

		player.addToTribe((TribeCard)c);
		board.removeFromUpperRow(index);
	}

	public void takeFromLowerRow(Player player, int index)
	{
		checkState(GameState.PLAYING);

		List<Card> row=board.getLowerRow();

		if(index<0 || index>=row.size())
			throw new IndexOutOfBoundsException(index);

		Card c=row.get(index);

		if(c.isEvent())
			throw new InvalidCardSelectionException("You can't choose this card, is an event");

		player.addToTribe((TribeCard)c);
		board.removeFromLowerRow(index);
	}

	//------------------TOTEM MANAGER------------------
	public void placeTotem(Player player, int index)
	{
		checkState(GameState.PLAYING);

		if(index<0 || index>=path.getPath().size())
			throw new IndexOutOfBoundsException(index);

		if(path.getAt(index).isOccupied())
			throw new SlotAlreadyOccupiedException(index);

		path.placeTotem(player, index);
		turnOrder.removeTotem(player);

		if(turnOrder.isEmpty())
			currentPhase=1;
	}

	//------------------OTHER METHODS------------------
	public void addPlayer(Player player)
	{
		checkState(GameState.SETUP);

		if(players.contains(player))
			throw new PlayerAlreadyInGameException("Player already exist in this game.");

		if(players.size()==5)
			throw new InvalidPlayerCountException("Maximum player number reached");

		players.add(player);
	}

	public List<Player> getTurnOrder()
	{
		return switch(currentPhase)
		{
			case 0 -> turnOrder.getTurnOrder();
			case 1 -> path.getTurnOrder();
			default -> null;
		};
	}

	public Player getCurrentPlayer()
	{
		return getTurnOrder().getFirst();
	}

	private void checkState(GameState expected)
	{
		if(currentState!=expected)
			throw new InvalidGameStateException(expected, currentState);
	}
}