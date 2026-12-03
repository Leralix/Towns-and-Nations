package org.leralix.tan.gui.user.player;

import org.leralix.tan.TownsAndNations;
import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.entity.Player;
import org.leralix.tan.data.timezone.TimeZoneManager;
import org.leralix.tan.gui.BasicGui;
import org.leralix.tan.gui.cosmetic.IconKey;
import org.leralix.tan.gui.user.MainMenu;
import org.leralix.tan.gui.user.property.PlayerPropertiesMenu;
import org.leralix.tan.gui.user.territory.history.PlayerTransactionHistory;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.utils.economy.EconomyUtil;

public class PlayerMenu extends BasicGui {


    public PlayerMenu(Player player) {
        super(player, Lang.HEADER_PLAYER_PROFILE, 3);
        open();
    }

    @Override
    public void open() {

        gui.setItem(1, 5, getPlayerHeadIcon());

        gui.setItem(2, 2, getBalanceButton());
        gui.setItem(2, 3, getPropertyButton());
        gui.setItem(2, 4, getNewsletterButton());
        gui.setItem(2, 5, getWarpButton());
        gui.setItem(2, 6, getTransactionHistory());
        gui.setItem(2, 7, getTimezoneButton());
        gui.setItem(2, 8, getLanguageButton());

        gui.setItem(3, 1, createBackArrow(player, MainMenu::new, langType));

        gui.open(player);
    }

    private GuiItem getPlayerHeadIcon() {
        return iconManager.get(IconKey.PLAYER_HEAD_ICON)
                .setName(Lang.GUI_PLAYER_ICON.get(player.getName()).translate(tanPlayer))
                .asGuiItem(player, langType);
    }

    private GuiItem getBalanceButton() {
        return iconManager.get(IconKey.PLAYER_BALANCE_ICON)
                .setName(Lang.GUI_YOUR_BALANCE.get(player.getName()).translate(tanPlayer))
                .setDescription(Lang.GUI_YOUR_BALANCE_DESC1.get(Double.toString(EconomyUtil.getBalance(player))))
                .asGuiItem(player, langType);
    }

    private GuiItem getPropertyButton() {
        return iconManager.get(IconKey.PLAYER_PROPERTY_ICON)
                .setName(Lang.GUI_PLAYER_MANAGE_PROPERTIES.translate(langType))
                .setDescription(Lang.GUI_PLAYER_MANAGE_PROPERTIES_DESC1.get())
                .setAction(event -> new PlayerPropertiesMenu(player).open())
                .asGuiItem(player, langType);
    }

    private GuiItem getNewsletterButton() {
        return iconManager.get(IconKey.NEWSLETTER_ICON)
                .setName(Lang.GUI_PLAYER_NEWSLETTER.translate(tanPlayer))
                .setDescription(
                        Lang.GUI_PLAYER_NEWSLETTER_DESC1.get(Integer.toString(TownsAndNations.getPlugin().getNewsletterStorage().getNbUnreadNewsletterForPlayer(player, tanPlayer)))
                )
                .setAction(event -> new NewsletterMenu(player).open())
                .asGuiItem(player, langType);
    }

    private GuiItem getTimezoneButton() {
        TimeZoneManager timeZoneManager = TownsAndNations.getPlugin().getTimeZoneManager();
        return iconManager.get(IconKey.TIMEZONE_BUTTON)
                .setName(Lang.GUI_TIMEZONE_BUTTON.translate(tanPlayer))
                .setDescription(
                        Lang.GUI_TIMEZONE_BUTTON_SERVER_ZONE.get(
                                timeZoneManager.getTimezoneEnum().getName(tanPlayer.getLang())),
                        Lang.GUI_TIMEZONE_BUTTON_PLAYER_ZONE.get(
                                tanPlayer.getTimeZone().getName(tanPlayer.getLang()))
                )
                .setAction(p -> new PlayerSelectTimezoneMenu(player))
                .asGuiItem(player, langType);
    }

    private GuiItem getLanguageButton() {

        LangType serverLang = Lang.getServerLang();
        LangType playerLang = tanPlayer.getLang();

        return iconManager.get(IconKey.LANGUAGE_ICON)
                .setName(Lang.GUI_LANGUAGE_BUTTON.translate(tanPlayer))
                .setDescription(
                        Lang.GUI_LANGUAGE_BUTTON_DESC1.get(serverLang.getName()),
                        Lang.GUI_LANGUAGE_BUTTON_DESC2.get(playerLang.getName())
                )
                .setAction(event -> new LangMenu(player).open())
                .asGuiItem(player, langType);
    }

    protected GuiItem getTransactionHistory() {
        return iconManager.get(IconKey.MISCELLANEOUS_SPENDING_ICON)
                .setName(Lang.GUI_TREASURY_MISCELLANEOUS_SPENDING.translate(tanPlayer))
                .setClickToAcceptMessage(Lang.GUI_GENERIC_CLICK_TO_OPEN_HISTORY)
                .setAction(action ->
                        new PlayerTransactionHistory(player, tanPlayer, p -> open())
                )
                .asGuiItem(player, langType);
    }

    protected GuiItem getWarpButton() {
        return iconManager.get(IconKey.WARP_ICON)
                .setName(Lang.GUI_WARP_BUTTON.translate(langType))
                .setDescription(Lang.GUI_WARP_BUTTON_DESC.get())
                .setClickToAcceptMessage(Lang.GUI_GENERIC_CLICK_TO_OPEN)
                .setAction(action -> new WarpMenu(player, p -> open()))
                .asGuiItem(player, langType);
    }
}
