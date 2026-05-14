package it.polimi.ingsw.DTOs;

import it.polimi.ingsw.Model.Cards.BuildingCard;
import it.polimi.ingsw.Model.Cards.Card;
import it.polimi.ingsw.Model.Cards.OfferCard;
import it.polimi.ingsw.Model.Game;
import it.polimi.ingsw.Model.Player;

import java.util.ArrayList;
import java.util.List;
import it.polimi.ingsw.Events.Handlers.GameFSM;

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
				player.getTribe().getCards().stream().map(Card::getId).toList(),
				player.getBuildings().stream().map(Card::getId).toList());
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

		//players (the current one is in the first position)
		Player currentPlayer=order.getFirst();

		List<PlayerDTO> players=new ArrayList<>();

		players.add(DTOMapper.toDTO(currentPlayer));

		players.addAll(game.getPlayers().stream()
				.filter(p -> !p.equals(currentPlayer))
				.map(DTOMapper::toDTO)
				.toList());

		//board
		List<String> upperRow=game.getBoard().getUpperRow().stream().map(Card::getId).toList();
		List<String> lowerRow=game.getBoard().getLowerRow().stream().map(Card::getId).toList();

		List<String> turnOrder=game.getTurnOrder().stream().map(Player::getId).toList();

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
				Integer.toString(game.getCurrentPhase()),
				game.getCurrentRound(),
				game.getCurrentEra(),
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
	 * Converts a list of players into a lobby DTO.
	 * @param players players in the lobby
	 * @param minPlayers minimum players required to start
	 * @param maxPlayers maximum players allowed
	 * @param canStart whether the lobby can start the game
	 * @return a {@link LobbyDTO} snapshot
	 */
	public static LobbyDTO toLobbyDTO(List<Player> players, int minPlayers, int maxPlayers, boolean canStart)
	{
		if(players==null)
			throw new NullPointerException("Players list can't be null");

		List<LobbyPlayerDTO> lobbyPlayers=players.stream()
				.map(p -> new LobbyPlayerDTO(p.getId(), p.getNickname(), p.isReady()))
				.toList();

		return new LobbyDTO(lobbyPlayers, minPlayers, maxPlayers, canStart);
	}
}