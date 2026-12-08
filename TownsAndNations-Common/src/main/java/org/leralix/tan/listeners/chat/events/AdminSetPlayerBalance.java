package org.leralix.tan.listeners.chat.events;

import org.leralix.tan.economy.TreasuryService;
import org.leralix.tan.TownsAndNations;
import org.bukkit.entity.Player;
import org.leralix.lib.data.SoundEnum;
import org.leralix.lib.utils.SoundUtil;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.gui.admin.AdminManagePlayer;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.listeners.chat.ChatListenerEvent;
import org.leralix.tan.utils.economy.EconomyUtil;
import org.leralix.tan.utils.text.TanChatUtils;

public class AdminSetPlayerBalance extends ChatListenerEvent {

    private final ITanPlayer targetPlayer;

    public AdminSetPlayerBalance(ITanPlayer targetPlayer) {
        super();
        this.targetPlayer = targetPlayer;
    }


    @Override
    protected boolean execute(Player player, ITanPlayer playerData, String message) {
        Double amount = parseStringToDouble(message);
        if (amount == null) {
            TanChatUtils.message(player, Lang.SYNTAX_ERROR_AMOUNT.translate(playerData));
            return false;
        }
        double oldBalance = EconomyUtil.getBalance(targetPlayer);
        EconomyUtil.setBalance(targetPlayer, amount);
        TreasuryService treasury = TownsAndNations.getPlugin().getTreasuryService();
        treasury.recordAdminAdjustment(treasury.account(targetPlayer), amount - oldBalance);
        SoundUtil.playSound(player, SoundEnum.MINOR_GOOD);
        openGui(p -> new AdminManagePlayer(player, targetPlayer), player);
        return true;
    }
}
