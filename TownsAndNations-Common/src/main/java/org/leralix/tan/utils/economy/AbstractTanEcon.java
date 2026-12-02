package org.leralix.tan.utils.economy;

import org.leralix.tan.data.player.ITanPlayer;

public abstract class AbstractTanEcon {

    public abstract double getBalance(ITanPlayer tanPlayer);

    public boolean has(ITanPlayer tanPlayer, double amount) {
        return getBalance(tanPlayer) > amount;
    }

    public abstract void withdrawPlayer(ITanPlayer tanPlayer, double amount);

    public abstract void depositPlayer(ITanPlayer s, double amount);

    public abstract String getMoneyIcon();

    public abstract String getPluginName();

}
