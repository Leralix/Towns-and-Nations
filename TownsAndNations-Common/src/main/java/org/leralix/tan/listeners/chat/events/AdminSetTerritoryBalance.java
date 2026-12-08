package org.leralix.tan.listeners.chat.events;

import org.leralix.tan.storage.database.transactions.TransactionType;
import org.leralix.tan.economy.TreasuryService;
import org.leralix.tan.TownsAndNations;
import org.bukkit.entity.Player;
import org.leralix.lib.data.SoundEnum;
import org.leralix.lib.utils.SoundUtil;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.listeners.chat.ChatListenerEvent;
import org.leralix.tan.utils.text.TanChatUtils;

import java.util.function.Consumer;

public class AdminSetTerritoryBalance extends ChatListenerEvent {

    private final Territory territoryData;
    private final Consumer<Player> onComplete;

    public AdminSetTerritoryBalance(Territory territoryData, Consumer<Player> onComplete) {
        this.territoryData = territoryData;
        this.onComplete = onComplete;
    }

    @Override
    protected boolean execute(Player player, ITanPlayer playerData, String message) {

        Double amount = parseStringToDouble(message);
        if (amount == null) {
            TanChatUtils.message(player, Lang.SYNTAX_ERROR_AMOUNT.translate(playerData));
            return false;
        }

        TreasuryService treasury = TownsAndNations.getPlugin().getTreasuryService();
        treasury.transfer(TransactionType.ADMIN_ADJUSTMENT, amount)
                .to(treasury.account(territoryData))
                .execute();

        SoundUtil.playSound(player, SoundEnum.MINOR_GOOD);
        openGui(onComplete, player);
        return true;
    }
}
