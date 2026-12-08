package org.leralix.tan.listeners.chat.events;

import org.leralix.tan.storage.database.transactions.TransactionType;
import org.leralix.tan.economy.TreasuryService;
import org.leralix.tan.TownsAndNations;
import org.bukkit.entity.Player;
import org.leralix.lib.data.SoundEnum;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.listeners.chat.ChatListenerEvent;
import org.leralix.tan.utils.economy.EconomyUtil;
import org.leralix.tan.utils.text.TanChatUtils;

public class RetrieveMoney extends ChatListenerEvent {
    private final Territory territoryData;

    public RetrieveMoney(Territory territoryData) {
        this.territoryData = territoryData;
    }

    @Override
    public boolean execute(Player player, ITanPlayer playerData, String message) {

        Double amount = parseStringToDouble(message);
        if (amount == null || amount <= 0) {
            TanChatUtils.message(player, Lang.SYNTAX_ERROR_AMOUNT.translate(playerData));
            return false;
        }

        if (amount > territoryData.getBalance()) {
            TanChatUtils.message(playerData, Lang.TERRITORY_NOT_ENOUGH_MONEY.get(territoryData.getColoredName(), Double.toString(amount - territoryData.getBalance())));
            return false;
        }
        TreasuryService treasury = TownsAndNations.getPlugin().getTreasuryService();
        treasury.transfer(TransactionType.RETRIEVE, amount)
                .from(treasury.account(territoryData))
                .to(treasury.account(player))
                .execute();

        TanChatUtils.message(playerData, Lang.TOWN_RETRIEVE_MONEY_SUCCESS.get(Double.toString(amount)), SoundEnum.MINOR_GOOD);
        return true;
    }
}
