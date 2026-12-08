package org.leralix.tan.listeners.chat.events;

import org.leralix.tan.storage.database.transactions.TransactionType;
import org.leralix.tan.economy.TreasuryService;
import org.bukkit.entity.Player;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Region;
import org.leralix.tan.data.territory.Town;
import org.leralix.tan.events.events.RegionCreatedInternalEvent;
import org.leralix.tan.gui.common.PlayerGUI;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.listeners.chat.ChatListenerEvent;
import org.leralix.tan.utils.constants.Constants;
import org.leralix.tan.utils.text.NameFilter;
import org.leralix.tan.utils.text.TanChatUtils;

public class CreateRegion extends ChatListenerEvent {

    private final int cost;

    public CreateRegion(int cost) {
        super();
        this.cost = cost;
    }

    @Override
    public boolean execute(Player player, ITanPlayer playerData, String message) {

        Town town = playerData.getTown();

        if(!town.isLeader(player)){
            TanChatUtils.message(player, Lang.PLAYER_ONLY_LEADER_CAN_PERFORM_ACTION.translate(playerData));
            return false;
        }

        if(town.getBalance() < cost){
            TanChatUtils.message(playerData, Lang.TERRITORY_NOT_ENOUGH_MONEY.get(town.getColoredName(), Double.toString(cost - town.getBalance())));
            return false;
        }

        String regionName = message == null ? "" : message.trim();

        if (!NameFilter.validateOrWarn(player, regionName, NameFilter.Scope.REGION)) {
            return false;
        }

        int maxSize = Constants.getRegionMaxNameSize();
        if(regionName.length() > maxSize){
            TanChatUtils.message(playerData, Lang.MESSAGE_TOO_LONG.get(Integer.toString(maxSize)));
            return false;
        }

        if(TownsAndNations.getPlugin().getRegionStorage().isNameUsed(regionName)){
            TanChatUtils.message(playerData, Lang.NAME_ALREADY_USED);
            return false;
        }

        createRegion(player, playerData, regionName, town);
        return true;
    }

    private void createRegion(Player player, ITanPlayer playerData, String regionName, Town capital) {
        TreasuryService treasury = TownsAndNations.getPlugin().getTreasuryService();
        treasury.transfer(TransactionType.TERRITORY_CREATION, cost)
                .from(treasury.account(capital))
                .execute();
        Region newRegion = TownsAndNations.getPlugin().getRegionStorage().newRegion(regionName, capital);

        TownsAndNations.getPlugin().getEventManager().callEvent(new RegionCreatedInternalEvent(newRegion, playerData));

        openGui(p -> PlayerGUI.dispatchPlayerRegion(player, playerData), player);
    }
}
