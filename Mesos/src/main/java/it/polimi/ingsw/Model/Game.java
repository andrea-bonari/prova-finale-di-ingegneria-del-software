package it.polimi.ingsw.Model;

import it.polimi.ingsw.DTOs.DTOMapper;
import it.polimi.ingsw.DTOs.OfferCardDTO;
import it.polimi.ingsw.Exceptions.*;
import it.polimi.ingsw.Model.Cards.*;
import it.polimi.ingsw.Utils.CardLoader;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Representing the core game model, managing players, board, and all game logic.
 */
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
	private int currentPhase;

	public Game()
	{
		this.players=new ArrayList<>();
		this.currentEra=1;
		this.currentRound=1;
		this.currentPhase=0;
	}

	//------------------COMMON METHODS------------------
	public void setCurrentPhase(int phase) {this.currentPhase=phase;}
	public int getCurrentPhase() {return currentPhase;}
	public int getCurrentEra() {return currentEra;}
	public List<Player> getPlayers() {return players;}
	public int getCurrentRound() {return currentRound;}
	public Board getBoard() {return board;}
	public List<OfferCard> getPath() {return path.getPath();}

    // Just for testing purposes
    public void setCurrentRound(int currentRound) {this.currentRound=currentRound;}

	//------------------GAME STATE MANAGER------------------
	/**
	 * Initialises the game by setting up the board, tribe deck, path and turn order card.<p>
	 * Distributes starting food to all players and fills the board with the initial cards.
	 * @throws IllegalStateException if no players have been added
	 * @throws InvalidPlayerCountException if the player count is outside [2, 5]
	 */
	public void start()
	{

		if(players.isEmpty())
			throw new IllegalStateException("Need players to start the game");

		if(players.size()<2 || players.size()>5)
			throw new InvalidPlayerCountException("Player number must be between 2 and 5");

		Collections.shuffle(players);

		this.board=new Board();
		try
		{
			this.tribeDeck=new TribeDeck(CardLoader.loadTribeCard(), players.size());
			this.path=new Path(CardLoader.loadPath(), players.size());
		}
		catch(IOException e)
		{
			throw new RuntimeException(e);
		}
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
		// Prolly post on the EventBroker, but I guess the controller's going to do that
	}

	/**
	 * Advances the game to the next round.<p>
	 * Resolve all active events, discard non-building lower row cards,
	 * moves upper row cards to the lower row and refill it.
	 * @throws InvalidGameStateException if the game isn't in PLAYING state
	 */
	public void nextRound()
    {
        resolveEvents();
		board.discardLowerRowNoBuildings();
		board.moveToLowerRow();
		refillUpperRow();

        if (currentRound != 10)
		    currentRound++;
	}

	/**
	 * Ends the game by resolving all remaining events and calculating the final score.
	 * @throws InvalidGameStateException if the game isn't in PLAYING state
	 */
	public void end()
	{
		resolveAllEvents();
		calculateFinalScore();
	}

	//------------------GAME STATE HELPERS------------------
	/**
	 * Refills the upper row of the board by drawing cards from the tribe deck
	 * until it reaches the expected size based on the number oof players.<p>
	 * If a card from a new era is drawn, {@link #handleEraChange} is triggered
	 */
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

	/**
	 * Handles the transition to a new era.<p>
	 * Removes the building cards from the lower row if transitioning to era 3,
	 * moves existing building cards from the upper row to the lower row,
	 * and draws new building cards for the upper row.
	 * @param newEra the era to transition to
	 */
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

	/**
	 * Calculate the final prestige score for all players.
	 */
	private void calculateFinalScore()
	{
		players.forEach(Player::calculateFinalScore);
	}

	/**
	 * Return the winner(s) of the game.<p>
	 * In case of a tie on prestige points, the player(s) with the most food win.
	 * @return the list of the winning players
	 */
	public List<Player> getWinners()
	{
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
	/**
	 * Resolve all events cards in the lower row for the current round.<p>
	 * Non-sustenance events are resolved first, followed by sustenance events.
	 * Within each group, cards are sorted by event type and then by era.
	 * @throws InvalidGameStateException if the game isn't in PLAYING state
	 */
	private void resolveEvents()
	{
		// Note, check state in controller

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

	/**
	 * Resolve all remaining events cards from both row at the end of the game.<p>
	 * Non-sustenance events are resolved first, followed by sustenance events.
	 * Within each group, cards are sorted by event type and then by era.
	 */
	private void resolveAllEvents()
	{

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
	/**
	 * Execute the action associated with the offer card occupied by the given player.<p>
	 * Applies the instant food reward directly to the player and returns a DTO describing
	 * the card selection actions to be resolved by the caller.
	 * @param player the player whose offer card action is being executed
	 * @return an {@link OfferCardDTO} containing the number of cards
	 * selectable from the upper and lower rows
	 */
	public OfferCardDTO executePathAction(Player player)
	{
		if(currentPhase!=1)
			throw new IllegalStateException("The game isn't in the correct phase");

		OfferCard offerCard=path.getOfferCard(player);

		player.addFood(offerCard.getFoodAmount());

		return DTOMapper.toDTO(offerCard);
	}

	/**
	 * Complete the current player's path action by removing their totem from the
	 * path and placing it back on the turn order card.<p>
	 * If all players have completed their actions, the game return to PLACE TOTEM phase.
	 * @param player the player completing the action
	 * @throws IllegalStateException if the game isn't in the correct phase
	 */
	public void completePathAction(Player player)
	{
		if(currentPhase!=1)
			throw new IllegalStateException("The game isn't in the correct phase");

		path.removeTotem(player);
		turnOrder.placeTotem(player);

		if(path.getTurnOrder().isEmpty())
			currentPhase=0;
	}

	/**
	 * Grants the player a card from the upper row at the given index, adding it to their tribe.
	 * @param player the acting player
	 * @param index the 0-based index of the card in the upper row
	 * @throws IndexOutOfBoundsException if the index is out of range
	 * @throws InvalidCardSelectionException if the selected card is an event card
	 */
	public void takeFromUpperRow(Player player, int index)
	{

		List<Card> row=board.getUpperRow();

		if(index<0 || index>=row.size())
			throw new IndexOutOfBoundsException(index);

		Card c=row.get(index);

		if(c.isEvent())
			throw new InvalidCardSelectionException("You can't choose this card, is an event");

		player.addToTribe((TribeCard)c);
		board.removeFromUpperRow(index);
	}

	/**
	 * Grants the player a card from the lower row at the given index, adding it to their tribe.
	 * @param player the acting player
	 * @param index the 0-based index of the card in the lower row
	 * @throws IndexOutOfBoundsException if the index is out of range
	 * @throws InvalidCardSelectionException if the selected card is an event card
	 */
	public void takeFromLowerRow(Player player, int index)
	{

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
	/**
	 * Places a player's totem to the offer card at the given path index, removing it from the turn order card.<p>
	 * If all players have placed their totems, the game advances to PATH RESOLVING phase.
	 * @param player the acting player
	 * @param index the 0-based index of the path slot
	 * @throws IndexOutOfBoundsException if the index is out of range
	 * @throws SlotAlreadyOccupiedException if the slot is already occupied
	 */
	public void placeTotem(Player player, int index)
	{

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
	/**
	 * Registers a new player before the game starts.
	 * @param player the player to add
	 * @throws PlayerAlreadyInGameException if the player is already registered
	 * @throws InvalidPlayerCountException if the 5-player cap is already reached
	 */
	public void addPlayer(Player player)
	{
		if(players.contains(player))
			throw new PlayerAlreadyInGameException("Player already exist in this game.");

		if(players.size()==5)
			throw new InvalidPlayerCountException("Maximum player number reached");

		players.add(player);
	}

	/**
	 * Removes a player by nickname.
	 * @param nickname player nickname
	 * @return true if removed, false otherwise
	 */
	public boolean removePlayer(String nickname)
	{
		return players.removeIf(p -> p.getNickname().equals(nickname));
	}

	/**
	 * Returns the player with the given nickname, or null if not found.
	 * 
	 * @param nickname
	 * @return the player with the given nickname, or null if not found
	 */
	public Player getPlayer(String nickname)
	{
		return players.stream()
					  .filter(p -> p.getNickname().equals(nickname))
					  .findFirst()
					  .orElse(null);
	}

	/**
	 * Returns the current turn order based on the active game phase.<p>
	 * In PLACE TOTEM phase, the order is determined by the turn order card.
	 * In PATH RESOLVE phase, the order is determined by the path.
	 * @return the ordered list of players, {@code null} if the phase is invalid
	 */
	public List<Player> getTurnOrder()
	{
		return switch(currentPhase)
		{
			case 0 -> getTotemOrder();
			case 1 -> {
				List<Player> order=new ArrayList<>(getPathOrder());

				for(Player p:getPlayers())
					for(BuildingCard bc:p.getBuildings())
						if(bc.getEffect().onEndRound()!=null)
						{
							order.add(p);
							break;
						}

				yield order;
			}
			default -> List.of();
		};
	}

	public List<Player> getTotemOrder()
	{
		return turnOrder.getTurnOrder();
	}

	public List<Player> getPathOrder()
	{
		return path.getTurnOrder();
	}

	/**
	 * Returns the player whose turn it currently is.
	 * @return the current player
	 */
	public Player getCurrentPlayer()
	{
		return getTurnOrder().getFirst();
	}
}