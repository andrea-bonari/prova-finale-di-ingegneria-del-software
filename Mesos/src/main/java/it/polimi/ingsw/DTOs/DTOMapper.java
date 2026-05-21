package it.polimi.ingsw.DTOs;

import it.polimi.ingsw.Database.Database;
import it.polimi.ingsw.Events.Handlers.GameFSM;
import it.polimi.ingsw.Model.Cards.BuildingCard;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Model.Cards.TurnOrderCard;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class responsible for converting model objects into their corresponding
 * Data Transfer Objects (DTOs).<p>
 * This class provides static mapping methods to transform domain entities into immutable
 * DTO representation used for data transfer between different layers.<p>
 * The mapping process extracts only the necessary data from the model,
 * avoiding exposure of internal logic.<p>
 * This class is not meant to be initialised.
 */
public class DTOMapper
{
 	/**
	 * Converts a {@link Player} into its corresponding DTO.
	 * @param player the player to convert
	 * @return a {@link PlayerDTO} containing a snapshot of the player's data
	 * @throws NullPointerException if {@code player} is {@code null}
	 */
	public static PlayerDTO toDTO(Player player)
	{
		if(player==null)
			throw new NullPointerException("Player can't be null");

		return new PlayerDTO(player.getId(),
				player.getNickname(),
				player.getFood(),
				player.getPrestigePoint(),
				player.getTribe().getCards().stream().map(Card::getId).toList());
	}

	/**
	 * Converts a {@link Game} into its corresponding DTO.<p>
	 * The resulting DTO represents a snapshot of the game state, including:
	 * players (with the current player in the first position), board rows,
	 * turn order and path.
	 * @param game the game to convert
	 * @return a {@link GameDTO} containing a snapshot of the game state
	 * @throws NullPointerException if {@code game} is {@code null}
	 */
	public static GameDTO toDTO(Game game, GameFSM gameFSM, List<Player> order)
	{
		if(game==null)
			throw new NullPointerException("Game can't be null");

		Player currentPlayer=null;
		List<PlayerDTO> players=new ArrayList<>();

		//players (the current one is in the first position)
		if(order!=null && !order.isEmpty())
		{
			currentPlayer=order.getFirst();
			players.add(toDTO(currentPlayer));
		}

		if(currentPlayer!=null)
		{
			final Player finalCurrent=currentPlayer;
			players.addAll(game.getPlayers().stream()
					.filter(p -> !p.equals(finalCurrent))
					.map(DTOMapper::toDTO)
					.toList());
		}

		//board
		List<String> upperRow=game.getBoard().getUpperRow().stream().map(Card::getId).toList();
		List<String> lowerRow=game.getBoard().getLowerRow().stream().map(Card::getId).toList();

		List<String> turnOrder=(order!=null)?order.stream().map(Player::getId).toList():new ArrayList<>();

		//path
		List<OfferCardDTO> path=new ArrayList<>(game.getPath().stream()
				.map(DTOMapper::toDTO)
				.toList());

		for(Player p:game.getPlayers())
			for(BuildingCard bc:p.getBuildings())
				if(bc.getEffect().onEndRound()!=null)
				{
					path.add(bc.getEffect().onEndRound());
					break;
				}

		return new GameDTO(gameFSM.getCurrentState().toString(),
				game.getCurrentRound(),
				game.getCurrentEra(),
				toDTO(game.getTurnOrderCard()),
				path,
				upperRow,
				lowerRow,
				turnOrder,
				players);
	}

	/**
	 * Converts a {@link OfferCard} into its corresponding DTO.
	 * @param offerCard the offer card to convert
	 * @return an {@link OfferCardDTO} containing the card's data
	 * @throws NullPointerException if {@code offerCard} is {@code null}
	 */
	public static OfferCardDTO toDTO(OfferCard offerCard)
	{
		if(offerCard==null)
			throw new NullPointerException("Offer card can't be null");

		return new OfferCardDTO(offerCard.getId(),
				offerCard.getOccupantId(),
				offerCard.getFoodAmount(),
				offerCard.getUpperAmount(),
				offerCard.getLowerAmount());
	}

	/**
	 * Convert a {@link TurnOrderCard} into its corresponding DTO.
	 * Each slot is mapped to the player's ID, or {@code null} if the slot is empty.
	 * The bonuses list mirror the turn order card to convert.
	 * @param toc the turn order card to convert
	 * @return a {@link TurnOrderCardDTO} containing a snapshot of slot occupancy and bonuses
	 * @throws NullPointerException id {@code toc} is {@code null}
	 */
	public static TurnOrderCardDTO toDTO(TurnOrderCard toc)
	{
		if(toc==null)
			throw new NullPointerException("Turn Order Card can't be null");

		List<String> slots=toc.getSlots().stream()
				.map(p -> p!=null?p.getId():null)
				.toList();

		List<Integer> bonus=toc.getSlotsWithBonus();

		return new TurnOrderCardDTO(slots, bonus);
	}

	public static LobbyStatusDTO toDTO(List<Player> players, int maxPlayers)
	{
		if(players==null)
			throw new NullPointerException("Players list can't be null");

		List<String> lobbyPlayers=players.stream()
				.map(Player::getNickname)
				.toList();

		return new LobbyStatusDTO("", lobbyPlayers, maxPlayers);
	}

	public static LeaderBoardDTO toDTO(List<Player> players)
	{
		List<LeaderBoardDTO.LeaderBoardEntryDTO> entries=new ArrayList<>();
		int currentPosition=1;

		for(int i=0; i<players.size(); i++)
		{
			Player current=players.get(i);

			if(i>0)
			{
				Player prev=players.get(i-1);

				if(current.getPrestigePoint()!=prev.getPrestigePoint() || current.getFood()!=prev.getFood())
					currentPosition=i+1;
			}

			entries.add(new LeaderBoardDTO.LeaderBoardEntryDTO(
					currentPosition,
					current.getNickname(),
					current.getPrestigePoint(),
					current.getFood()));
		}

		return new LeaderBoardDTO(entries);
	}


    // Vararg because the JVM does type erasure and doesn't like it
    public static DatabaseDTO toDTO(String... elems)
    {
        List<DatabaseDTO.DatabaseEntryDTO> entries=new ArrayList<>();

        for (String elem : elems) {
            String[] elemArr = elem.split(":");
            entries.add(new DatabaseDTO.DatabaseEntryDTO(Integer.parseInt(elemArr[0]), elemArr[1], Integer.parseInt(elemArr[2])));
        };

        return new DatabaseDTO(entries);
    }
}