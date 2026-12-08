package org.leralix.tan.listeners.chat.events;

import org.leralix.tan.storage.database.transactions.TransactionType;
import org.leralix.tan.economy.TreasuryService;
import org.leralix.tan.TownsAndNations;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.leralix.lib.data.SoundEnum;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Nation;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.data.territory.Town;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.listeners.chat.ChatListenerEvent;
import org.leralix.tan.utils.constants.Constants;
import org.leralix.tan.utils.file.FileUtil;
import org.leralix.tan.utils.text.NameFilter;
import org.leralix.tan.utils.text.TanChatUtils;

import java.util.function.Consumer;

public class ChangeTerritoryName extends ChatListenerEvent {

    private final Territory territoryToRename;
    private final int cost;
    private final Consumer<Player> guiCallback;

    public ChangeTerritoryName(@NotNull Territory territoryToRename, int cost, Consumer<Player> guiCallback) {
        this.territoryToRename = territoryToRename;
        this.cost = cost;
        this.guiCallback = guiCallback;
    }

    @Override
    public boolean execute(Player player, ITanPlayer playerData, String newName) {

        int maxSize;
        NameFilter.Scope nameFilterScope;
        if (territoryToRename instanceof Town) {
            maxSize = Constants.getTownMaxNameSize();
            nameFilterScope = NameFilter.Scope.TOWN;
        }
        else if (territoryToRename instanceof Nation) {
            maxSize = Constants.getNationMaxNameSize();
            nameFilterScope = NameFilter.Scope.NATION;
        }
        else {
            maxSize = Constants.getRegionMaxNameSize();
            nameFilterScope = NameFilter.Scope.REGION;
        }

        if (!NameFilter.validateOrWarn(player, newName, nameFilterScope)) {
            return false;
        }

        if(newName.length() > maxSize){
            TanChatUtils.message(playerData, Lang.MESSAGE_TOO_LONG.get(Integer.toString(maxSize)));
            return false;
        }

        if (territoryToRename.getBalance() < cost) {
            TanChatUtils.message(playerData, Lang.TERRITORY_NOT_ENOUGH_MONEY.get(
                    territoryToRename.getColoredName(),
                    Double.toString(cost - territoryToRename.getBalance()))
            );
            return true;
        }

        TanChatUtils.message(playerData, Lang.CHANGE_MESSAGE_SUCCESS.get(
                territoryToRename.getName(),
                newName
        ), SoundEnum.GOOD);

        TreasuryService treasury = TownsAndNations.getPlugin().getTreasuryService();
        treasury.transfer(TransactionType.CHANGE_TERRITORY_NAME, cost)
                .from(treasury.account(territoryToRename))
                .execute();
        FileUtil.addLineToHistory(Lang.HISTORY_TOWN_NAME_CHANGED.get(player.getName(), territoryToRename.getName(), newName));
        territoryToRename.setName(newName);
        openGui(guiCallback, player);
        return true;
    }
}
