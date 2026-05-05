package it.polimi.ingsw.DTOs;

import java.io.Serializable;
import java.util.List;

/**
 * Data Transfer Object representing a snapshot of a player's data.
 * @param id the player's ID
 * @param nickname the player's nickname
 * @param food the amount of food the player has
 * @param prestige the player's prestige points
 * @param tribe list of card IDs representing the player's tribe
 * @param buildings list of card IDs representing the player's buildings
 */
public record PlayerDTO(String id,
						String nickname,
						int food,
						int prestige,
						List<String> tribe,
						List<String> buildings) implements Serializable {}