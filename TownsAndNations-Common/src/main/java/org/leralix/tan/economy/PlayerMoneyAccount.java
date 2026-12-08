package org.leralix.tan.economy;

import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.utils.economy.EconomyUtil;

public class PlayerMoneyAccount implements MoneyAccount {

    private final ITanPlayer player;

    public PlayerMoneyAccount(ITanPlayer tanPlayer) {
        this.player = tanPlayer;
    }

    @Override
    public String getAccountID() {
        return player.getID().toString();
    }

    @Override
    public double getBalance() {
        return EconomyUtil.getBalance(player);
    }

    @Override
    public void deposit(double amount) {
        EconomyUtil.addFromBalance(player, amount);
    }

    @Override
    public void withdraw(double amount) {
        EconomyUtil.removeFromBalance(player, amount);
    }
}
