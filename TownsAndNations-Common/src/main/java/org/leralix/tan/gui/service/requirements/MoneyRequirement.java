package org.leralix.tan.gui.service.requirements;

import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.economy.MoneyAccount;
import org.leralix.tan.economy.PlayerMoneyAccount;
import org.leralix.tan.economy.TerritoryMoneyAccount;
import org.leralix.tan.economy.TreasuryService;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.Placeholder;
import org.leralix.tan.storage.database.transactions.TransactionType;
import org.leralix.tan.utils.text.NumberUtil;

public class MoneyRequirement extends IndividualRequirementWithCost {

    private final MoneyAccount moneyAccount;
    private final double amount;
    private final TransactionType transactionType;


    public MoneyRequirement(ITanPlayer player, double amount, TransactionType transactionType) {
        this(new PlayerMoneyAccount(player), amount, transactionType);
    }
    public MoneyRequirement(Territory territory, double amount, TransactionType transactionType) {
        this(new TerritoryMoneyAccount(territory), amount, transactionType);
    }
    /**
     * @param transactionType Reason of the payment, shown in the transaction history
     */
    private MoneyRequirement(MoneyAccount moneyAccount, double amount, TransactionType transactionType) {
        this.moneyAccount = moneyAccount;
        this.amount = amount;
        this.transactionType = transactionType;
    }

   @Override
    public Placeholder getLine() {
        double cost = getCost();
        if(cost == 0){
            return null;
        }
        if(isInvalid()){
            return Lang.REQUIREMENT_COST_NEGATIVE.get(Double.toString(cost));
        } else {
            return Lang.REQUIREMENT_COST_POSITIVE.get(Double.toString(cost));
        }
    }

    @Override
    public boolean isInvalid() {
        return moneyAccount.getBalance() < getCost();
    }

    public double getCost() {
        return NumberUtil.roundWithDigits(amount);
    }

    @Override
    public void actionDone() {
        double cost = getCost();
        TreasuryService treasury = TownsAndNations.getPlugin().getTreasuryService();
        treasury.transfer(transactionType, cost)
                .from(moneyAccount)
                .execute();
    }
}
