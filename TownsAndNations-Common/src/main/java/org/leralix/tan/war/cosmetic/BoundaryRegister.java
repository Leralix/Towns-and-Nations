package org.leralix.tan.war.cosmetic;

import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;

public class BoundaryRegister {

    private final Set<Player> players = new HashSet<>();


    public void switchPlayer(Player player){
        if(players.contains(player)){
            players.remove(player);
        }
        else {
            players.add(player);
        }
    }

    public boolean isRegistered(Player player){
        return players.contains(player);
    }

}
