package org.leralix.tan.listeners.chat.events;

import org.leralix.tan.storage.database.transactions.TransactionType;
import org.leralix.tan.economy.TreasuryService;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Town;
import org.leralix.tan.events.events.TownCreatedInternalEvent;
import org.leralix.tan.gui.common.PlayerGUI;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.listeners.chat.ChatListenerEvent;
import org.leralix.tan.storage.stored.TownStorage;
import org.leralix.tan.utils.constants.Constants;
import org.leralix.tan.utils.economy.EconomyUtil;
import org.leralix.tan.utils.file.FileUtil;
import org.leralix.tan.utils.text.NameFilter;
import org.leralix.tan.utils.text.TanChatUtils;

public class CreateTown extends ChatListenerEvent {

    private final int cost;

    /**
     * If {@code setCapitalAtCreation: true}, defines the chunk that will be claimed when naming the city
     * Make sure the chunk can be claimed because the town will be created even if the chunk is not claimable
     */
    private final @Nullable Chunk chunkToClaim;

    public CreateTown(int cost) {
        super();
        this.cost = cost;
        this.chunkToClaim = null;
    }

    public CreateTown(int cost, @Nullable Chunk chunkToClaim) {
        super();
        this.cost = cost;
        this.chunkToClaim = chunkToClaim;
    }

    @Override
    public boolean execute(Player player, ITanPlayer playerData,  String message) {
        double playerBalance = EconomyUtil.getBalance(player);

        if (playerBalance < cost) {
            TanChatUtils.message(playerData, Lang.PLAYER_NOT_ENOUGH_MONEY_EXTENDED.get(Double.toString(cost - playerBalance)));
            return false;
        }

        int minSize = Constants.getPrefixSize().getMinVal();
        int maxSize = Constants.getTownMaxNameSize();

        String townName = message == null ? "" : message.trim();

        if (!NameFilter.validateOrWarn(player, townName, NameFilter.Scope.TOWN)) {
            return false;
        }

        if (checkMessageLength(player, townName, minSize, maxSize, playerData.getLang())){
            return false;
        }

        TownStorage townStorage = TownsAndNations.getPlugin().getTownStorage();
        if (townStorage.isNameUsed(townName)) {
            TanChatUtils.message(player, Lang.NAME_ALREADY_USED.translate(playerData));
            return false;
        }
        Town createdTown = createTown(player, playerData, townName, townStorage);

        if(chunkToClaim != null){
            createdTown.claimChunkSucess(player, chunkToClaim, true);
        }

        return true;
    }

    public Town createTown(Player player, ITanPlayer playerData, String message, TownStorage townStorage) {

        Town newTown = townStorage.newTown(message, playerData);
        TreasuryService treasury = TownsAndNations.getPlugin().getTreasuryService();
        treasury.transfer(TransactionType.TERRITORY_CREATION, cost)
                .from(treasury.account(playerData))
                .execute();

        TownsAndNations.getPlugin().getEventManager().callEvent(new TownCreatedInternalEvent(newTown, playerData));
        FileUtil.addLineToHistory(Lang.TOWN_CREATED_NEWSLETTER.get(player.getName(), newTown.getName()));

        Bukkit.getScheduler().runTask(TownsAndNations.getPlugin(), () -> TownsAndNations.getPlugin().getTeamUtils().setIndividualScoreBoard(player));

        openGui(p -> PlayerGUI.dispatchPlayerTown(player, playerData), player);
        return newTown;
    }
}
