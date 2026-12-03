package org.leralix.tan.storage;

import org.bukkit.entity.Player;
import org.leralix.tan.gui.scope.ClaimType;

import java.util.HashMap;
import java.util.Map;

public class PlayerAutoClaimStorage {

    private final Map<Player, ClaimType> playerList = new HashMap<>();

    public void addPlayer(Player player, ClaimType chunkType) {
        playerList.put(player, chunkType);
    }

    public void removePlayer(Player player) {
        playerList.remove(player);
    }

    public boolean containsPlayer(Player player) {
        return playerList.containsKey(player);
    }

    public ClaimType getChunkType(Player player) {
        return playerList.get(player);
    }

}
