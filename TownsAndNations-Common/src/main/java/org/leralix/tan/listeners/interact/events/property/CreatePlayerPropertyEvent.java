package org.leralix.tan.listeners.interact.events.property;

import org.leralix.tan.storage.database.transactions.TransactionDetails;
import org.leralix.tan.storage.database.transactions.TransactionType;
import org.leralix.tan.economy.TreasuryService;
import org.leralix.tan.TownsAndNations;
import org.bukkit.entity.Player;
import org.leralix.tan.data.building.property.PropertyData;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Town;

public class CreatePlayerPropertyEvent extends CreatePropertyEvent {

    public CreatePlayerPropertyEvent(Player player, ITanPlayer playerData, Town townData) {
        super(player, playerData, townData);
    }

    @Override
    protected PropertyData createProperty() {
        PropertyData property = townData.registerNewProperty(position1, position2, tanPlayer);

        TreasuryService treasury = TownsAndNations.getPlugin().getTreasuryService();
        treasury.transfer(TransactionType.CREATE_PROPERTY, cost)
                .from(treasury.account(tanPlayer))
                .to(treasury.account(townData))
                .detail(TransactionDetails.PROPERTY_ID, property.getPropertyID())
                .detail(TransactionDetails.TAX, townData.getTaxOnCreatingProperty())
                .execute();

        return property;
    }
}
