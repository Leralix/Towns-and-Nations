package org.tan.api.interfaces.requirement;

import org.bukkit.entity.Player;
import org.tan.api.interfaces.territory.TanTerritory;

/**
 * Information about a level up being displayed to a player.
 *
 * @param territory    the territory leveling up (town, region or nation)
 * @param currentLevel the current level of the territory
 * @param targetLevel  the level the territory would reach
 * @param viewer       the player looking at the menu
 */
public record TanLevelUpContext(TanTerritory territory, int currentLevel, int targetLevel, Player viewer) {
}
