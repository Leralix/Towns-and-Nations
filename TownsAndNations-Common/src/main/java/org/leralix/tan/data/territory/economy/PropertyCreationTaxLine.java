package org.leralix.tan.data.territory.economy;

import dev.triumphteam.gui.guis.Gui;
import org.bukkit.entity.Player;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.TownData;
import org.leralix.tan.data.territory.rank.RolePermission;
import org.leralix.tan.gui.cosmetic.IconKey;
import org.leralix.tan.gui.cosmetic.IconManager;
import org.leralix.tan.gui.user.territory.TreasuryMenu;
import org.leralix.tan.gui.user.territory.history.TerritoryTransactionHistory;
import org.leralix.tan.lang.FilledLang;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.listeners.chat.PlayerChatListenerStorage;
import org.leralix.tan.listeners.chat.events.treasury.SetCreatePropertyTax;
import org.leralix.tan.storage.database.transactions.TransactionType;
import org.leralix.tan.utils.text.TanChatUtils;

import java.util.Collections;
import java.util.List;


public class PropertyCreationTaxLine extends ProfitLine {


    public PropertyCreationTaxLine(TownData townData) {
        super(townData);
    }

    @Override
    public double getMoney() {
        return 0;
    }

    @Override
    public List<FilledLang> getLine() {
        return Collections.emptyList();
    }

    @Override
    public void addItems(IconManager iconManager, Gui gui, Player player, ITanPlayer tanPlayer, LangType lang) {

        gui.setItem(4, 2,
                iconManager.get(IconKey.CREATE_TAX_ICON)
                        .setName(Lang.GUI_TREASURY_CREATE_PROPERTY_TAX.translate(lang))
                        .setDescription(
                                Lang.GUI_TREASURY_CREATE_PROPERTY_TAX_DESC1.get(Double.toString(territoryData.getTaxOnCreatingProperty()))
                        )
                        .setClickToAcceptMessage(
                                Lang.GUI_GENERIC_CLICK_TO_OPEN_HISTORY,
                                Lang.RIGHT_CLICK_TO_SET_TAX
                        )
                        .setAction(action -> {
                            action.setCancelled(true);
                            if (!territoryData.doesPlayerHavePermission(tanPlayer, RolePermission.MANAGE_TAXES)) {
                                TanChatUtils.message(player, Lang.PLAYER_NO_PERMISSION.translate(lang));
                                return;
                            }
                            if (action.isLeftClick()) {
                                new TerritoryTransactionHistory(player, territoryData, TransactionType.CREATE_PROPERTY, p -> new TreasuryMenu(player, territoryData));
                            } else if (action.isRightClick()) {
                                TanChatUtils.message(player, Lang.TOWN_SET_TAX_IN_CHAT.translate(lang));
                                PlayerChatListenerStorage.register(player, lang, new SetCreatePropertyTax(territoryData, p -> new TreasuryMenu(player, territoryData)));
                            }
                        })
                        .asGuiItem(player, lang)
                );
    }

    @Override
    public boolean isRecurrent() {
        return false;
    }
}
