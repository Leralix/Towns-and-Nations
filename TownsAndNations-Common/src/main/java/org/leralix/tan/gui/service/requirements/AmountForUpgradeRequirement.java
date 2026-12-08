package org.leralix.tan.gui.service.requirements;

import org.leralix.tan.storage.database.transactions.TransactionDetails;
import org.leralix.tan.storage.database.transactions.TransactionType;
import org.leralix.tan.economy.TreasuryService;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.data.upgrade.Upgrade;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.Placeholder;
import org.leralix.tan.utils.text.NumberUtil;

import java.util.List;

public class AmountForUpgradeRequirement extends IndividualRequirementWithCost {

    private final Territory territoryData;
    private final Upgrade upgrade;
    private final List<Integer> costs;

    public AmountForUpgradeRequirement(Territory territoryData, Upgrade upgrade, List<Integer> costs) {
        this.territoryData = territoryData;
        this.upgrade = upgrade;
        this.costs = costs;
    }

   @Override
    public Placeholder getLine() {
        double cost = getCost();
        if(isInvalid()){
            return Lang.REQUIREMENT_COST_NEGATIVE.get(Double.toString(cost));
        } else {
            return Lang.REQUIREMENT_COST_POSITIVE.get(Double.toString(cost));
        }
    }

    @Override
    public boolean isInvalid() {
        return territoryData.getBalance() < getCost();
    }

    public double getCost() {
        int level = territoryData.getNewLevel().getLevel(upgrade);
        if (costs.size() <= level)
            return NumberUtil.roundWithDigits(costs.getLast());
        return NumberUtil.roundWithDigits(costs.get(level));
    }

    @Override
    public void actionDone() {
        double cost = getCost();
        TreasuryService treasury = TownsAndNations.getPlugin().getTreasuryService();
        treasury.transfer(TransactionType.UPGRADE, cost)
                .from(treasury.account(territoryData))
                .detail(TransactionDetails.UPGRADE_ID, upgrade.getID())
                .detail(TransactionDetails.NEW_LEVEL, territoryData.getNewLevel().getLevel(upgrade))
                .execute();
    }
}
