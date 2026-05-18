package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LobbyStatusDTO;
import it.polimi.ingsw.DTOs.WinnersDTO;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

/**
 * Marker interface for network packets exchanged between client and server.
 */
public sealed interface Packet extends Serializable
{
	record GamePacket(GameDTO dto) implements Packet {}
	record ErrorPacket(String error) implements Packet {}
	record EndGamePacket(WinnersDTO dto) implements Packet {}
	record InitLobbyPacket(List<String> availableLobbies, UUID id) implements Packet {}
	record LobbyStatusPacket(LobbyStatusDTO dto) implements Packet {}
	record LobbySelectedPacket(boolean requireSetPlayers) implements Packet {}
}
