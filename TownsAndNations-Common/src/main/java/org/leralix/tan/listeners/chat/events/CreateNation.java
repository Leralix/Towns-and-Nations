package org.leralix.tan.listeners.chat.events;

import org.leralix.tan.storage.database.transactions.TransactionType;
import org.leralix.tan.economy.TreasuryService;
import org.bukkit.entity.Player;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Nation;
import org.leralix.tan.data.territory.Region;
import org.leralix.tan.events.events.NationCreatedInternalEvent;
import org.leralix.tan.gui.common.PlayerGUI;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.listeners.chat.ChatListenerEvent;
import org.leralix.tan.utils.constants.Constants;
import org.leralix.tan.utils.file.FileUtil;
import org.leralix.tan.utils.text.NameFilter;
import org.leralix.tan.utils.text.TanChatUtils;

public class CreateNation extends ChatListenerEvent {

    private final int cost;

    public CreateNation(int cost) {
        super();
        this.cost = cost;
    }

    @Override
    public boolean execute(Player player, ITanPlayer tanPlayer, String message) {

        if (!tanPlayer.hasRegion()) {
            TanChatUtils.message(player, Lang.PLAYER_NO_REGION.translate(tanPlayer));
            return false;
        }

        Region regionData = tanPlayer.getRegion();

        if (!regionData.isLeader(tanPlayer)) {
            TanChatUtils.message(player, Lang.PLAYER_ONLY_LEADER_CAN_PERFORM_ACTION.translate(tanPlayer));
            return false;
        }

        if (regionData.getBalance() < cost) {
            TanChatUtils.message(tanPlayer, Lang.TERRITORY_NOT_ENOUGH_MONEY.get(regionData.getColoredName(), Double.toString(cost - regionData.getBalance())));
            return false;
        }

        String nationName = message == null ? "" : message.trim();

        if (!NameFilter.validateOrWarn(player, nationName, NameFilter.Scope.NATION)) {
            return false;
        }

        int maxSize = Constants.getNationMaxNameSize();
        if (nationName.length() > maxSize) {
            TanChatUtils.message(tanPlayer, Lang.MESSAGE_TOO_LONG.get(Integer.toString(maxSize)));
            return false;
        }

        if (TownsAndNations.getPlugin().getNationStorage().isNameUsed(nationName)) {
            TanChatUtils.message(tanPlayer, Lang.NAME_ALREADY_USED);
            return false;
        }

        createNation(player, tanPlayer, nationName, regionData);
        return true;
    }

    private void createNation(Player player, ITanPlayer playerData, String nationName, Region capital) {
        TreasuryService treasury = TownsAndNations.getPlugin().getTreasuryService();
        treasury.transfer(TransactionType.TERRITORY_CREATION, cost)
                .from(treasury.account(capital))
                .execute();
        Nation nation = TownsAndNations.getPlugin().getNationStorage().newNation(nationName, capital);

        TownsAndNations.getPlugin().getEventManager().callEvent(new NationCreatedInternalEvent(nation, playerData));
        FileUtil.addLineToHistory(Lang.NATION_CREATED_NEWSLETTER.get(player.getName(), nation.getName()));

        openGui(p -> PlayerGUI.dispatchPlayerNation(player, playerData), player);
    }
}
