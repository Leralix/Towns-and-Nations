package org.leralix.tan.data.territory.economy;

import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.entity.Player;
import org.leralix.lib.data.SoundEnum;
import org.leralix.lib.utils.SoundUtil;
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
import org.leralix.tan.listeners.chat.events.treasury.SetTerritoryTax;
import org.leralix.tan.storage.database.transactions.TransactionType;
import org.leralix.tan.utils.economy.EconomyUtil;
import org.leralix.tan.utils.text.StringUtil;
import org.leralix.tan.utils.text.TanChatUtils;

import java.util.Collections;
import java.util.List;

public class PlayerTaxLine extends ProfitLine {

    double actualTaxes = 0;
    double missingTaxes = 0;

    public PlayerTaxLine(TownData townData) {
        super(townData);
        double flatTax = townData.getTax();

        for(ITanPlayer tanPlayer : townData.getITanPlayerList()) {
            if (!tanPlayer.getTownRank().isPayingTaxes()) {
                continue;
            }
            if (EconomyUtil.getBalance(tanPlayer) < flatTax){
                missingTaxes += flatTax;
            }
            else{
                actualTaxes += flatTax;
            }
        }

    }

    @Override
    protected double getMoney() {
        return actualTaxes;
    }

    @Override
    public List<FilledLang> getLine() {
        if (missingTaxes > 0)
            return Collections.singletonList(Lang.PLAYER_TAX_MISSING_LINE.get(StringUtil.getColoredMoney(getMoney()), StringUtil.formatMoney(missingTaxes)));
        else
            return Collections.singletonList(Lang.PLAYER_TAX_LINE.get(StringUtil.getColoredMoney(getMoney())));
    }

    @Override
    public void addItems(IconManager iconManager, Gui gui, Player player, ITanPlayer playerData, LangType lang) {

        gui.setItem(2, 2, getDecreaseButton(iconManager, player, lang, playerData));
        gui.setItem(2, 3, getInfoIcon(iconManager, player, lang, playerData));
        gui.setItem(2, 4, getIncreaseButton(iconManager, player, lang, playerData));
    }

    private GuiItem getIncreaseButton(IconManager iconManager, Player player, LangType lang, ITanPlayer tanPlayer) {
        return iconManager.get(IconKey.TAX_INCREASE_ICON)
                .setName(Lang.GUI_TREASURY_INCREASE_TAX.translate(lang))
                .setDescription(
                        Lang.GUI_INCREASE_1_DESC.get(),
                        Lang.GUI_INCREASE_10_DESC.get()
                )
                .setAction(action -> {
                    action.setCancelled(true);

                    if (!territoryData.doesPlayerHavePermission(tanPlayer, RolePermission.MANAGE_TAXES)) {
                        TanChatUtils.message(player, Lang.PLAYER_NO_PERMISSION.translate(lang));
                        return;
                    }

                    int amountToAdd = action.isShiftClick() ? 10 : 1;

                    territoryData.addToTax(amountToAdd);
                    SoundUtil.playSound(player, SoundEnum.ADD);
                    new TreasuryMenu(player, territoryData);
                })
                .asGuiItem(player, lang);
    }

    private GuiItem getInfoIcon(IconManager iconManager, Player player, LangType lang, ITanPlayer tanPlayer) {
        return iconManager.get(IconKey.TAX_INFO_ICON)
                .setName(Lang.GUI_TREASURY_FLAT_TAX.translate(lang))
                .setDescription(
                        Lang.GUI_TREASURY_FLAT_TAX_DESC1.get(StringUtil.formatMoney(territoryData.getTax()))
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
                        new TerritoryTransactionHistory(player, territoryData, TransactionType.TAXES, p -> new TreasuryMenu(player, territoryData));
                    } else if (action.isRightClick()) {
                        TanChatUtils.message(player, Lang.TOWN_SET_TAX_IN_CHAT.translate(lang));
                        PlayerChatListenerStorage.register(player, lang, new SetTerritoryTax(territoryData, p -> new TreasuryMenu(player, territoryData)));
                    }
                })
                .asGuiItem(player, lang);
    }

    private GuiItem getDecreaseButton(IconManager iconManager, Player player, LangType lang, ITanPlayer tanPlayer) {
        return iconManager.get(IconKey.TAX_DECREASE_ICON)
                .setName(Lang.GUI_TREASURY_LOWER_TAX.translate(lang))
                .setDescription(
                        Lang.GUI_DECREASE_1_DESC.get(),
                        Lang.GUI_DECREASE_10_DESC.get()
                )
                .setAction(action -> {
                    action.setCancelled(true);
                    if (!territoryData.doesPlayerHavePermission(tanPlayer, RolePermission.MANAGE_TAXES)) {
                        TanChatUtils.message(player, Lang.PLAYER_NO_PERMISSION.translate(lang));
                        return;
                    }

                    double currentTax = territoryData.getTax();
                    int amountToRemove = action.isShiftClick() && currentTax > 9 ? 10 : 1;

                    if (currentTax <= 0) {
                        TanChatUtils.message(player, Lang.GUI_TREASURY_CANT_TAX_LESS.translate(lang));
                        return;
                    }
                    SoundUtil.playSound(player, SoundEnum.REMOVE);

                    territoryData.addToTax(-amountToRemove);
                    new TreasuryMenu(player, territoryData);
                })
                .asGuiItem(player, lang);
    }

    @Override
    public boolean isRecurrent() {
        return true;
    }
}
