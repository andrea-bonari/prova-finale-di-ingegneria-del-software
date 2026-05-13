package it.polimi.ingsw.Network.common.packets;

import it.polimi.ingsw.DTOs.GameDTO;
import it.polimi.ingsw.DTOs.LobbyDTO;
import it.polimi.ingsw.DTOs.WinnersDTO;

import java.io.Serializable;

/**
 * Marker interface for network packets exchanged between client and server.
 */
public sealed interface Packet extends Serializable
{
	record GamePacket(GameDTO dto) implements Packet {}
	record ErrorPacket(String error) implements Packet {}
	record EndGamePacket(WinnersDTO dto) implements Packet {}
	record LobbyPacket(LobbyDTO dto) implements Packet {}
}
