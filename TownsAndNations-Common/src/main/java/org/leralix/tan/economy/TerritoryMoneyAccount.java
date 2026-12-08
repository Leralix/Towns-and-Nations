package org.leralix.tan.economy;

import org.leralix.tan.data.territory.Territory;

public class TerritoryMoneyAccount implements MoneyAccount {

    private final Territory territory;

    public TerritoryMoneyAccount(Territory territory) {
        this.territory = territory;
    }

    @Override
    public String getAccountID() {
        return territory.getID();
    }

    @Override
    public double getBalance() {
        return territory.getBalance();
    }

    @Override
    public void deposit(double amount) {
        territory.addToBalance(amount);
    }

    @Override
    public void withdraw(double amount) {
        territory.removeFromBalance(amount);
    }
}
