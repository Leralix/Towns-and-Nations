package org.leralix.tan.gui.user.territory;

import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Town;
import org.leralix.lib.data.SoundEnum;
import org.leralix.tan.gui.common.ConfirmMenu;
import org.leralix.tan.gui.cosmetic.IconKey;
import org.leralix.tan.gui.user.MainMenu;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.utils.constants.Constants;
import org.leralix.tan.utils.text.TanChatUtils;

public class TownMenu extends TerritoryMenu {

    private final Town townData;

    public TownMenu(Player player, ITanPlayer tanPlayer, Town townData) {
        super(player, Lang.HEADER_TOWN_MENU.get(tanPlayer.getTown().getName()), townData);
        this.townData = townData;
        open();
    }

    @Override
    public void open() {
        setupCommonLayout(Material.BLUE_STAINED_GLASS_PANE);
        gui.setItem(3, 8, getLandmarksButton());
        if (Constants.enableLeaveTownButton()) {
            gui.setItem(4, 9, getLeaveTownButton());
        }
        gui.open(player);
    }

    @Override
    protected GuiItem getSettingsButton() {
        return createSettingsButton(Lang.GUI_TOWN_SETTINGS_ICON_DESC1.get(), p -> new TownSettingsMenu(player, townData, this));
    }

    private GuiItem getLeaveTownButton() {
        return iconManager.get(IconKey.TOWN_QUIT_TOWN_ICON)
                .setName(Lang.GUI_TOWN_SETTINGS_LEAVE_TOWN.translate(tanPlayer.getLang()))
                .setDescription(
                        Lang.GUI_TOWN_SETTINGS_LEAVE_TOWN_DESC1.get(townData.getName()),
                        Lang.GUI_TOWN_SETTINGS_LEAVE_TOWN_DESC2.get()
                )
                .setAction(event -> {
                    if (townData.isLeader(tanPlayer)) {
                        TanChatUtils.message(player, Lang.LEADER_CANNOT_QUIT_TOWN.translate(langType), SoundEnum.NOT_ALLOWED);
                        return;
                    }
                    new ConfirmMenu(
                            player,
                            Lang.CONFIRM_LEAVE_TOWN.get(townData.getName()),
                            this::leaveTown,
                            this::open
                    );
                })
                .asGuiItem(player, langType);
    }

    private void leaveTown() {
        if (townData.isLeader(tanPlayer)) {
            return;
        }
        String townName = townData.getName();
        townData.removePlayer(tanPlayer);
        townData.broadcastMessageWithSound(Lang.TOWN_BROADCAST_PLAYER_LEAVE_THE_TOWN.get(player.getName()), SoundEnum.BAD);
        TanChatUtils.message(player, Lang.TOWN_LEAVE_SUCCESS.get(townName), SoundEnum.BAD);
        new MainMenu(player);
    }

    private GuiItem getLandmarksButton() {
        return iconManager.get(IconKey.TOWN_LANDMARKS_ICON)
                .setName(Lang.ADMIN_GUI_LANDMARK_ICON.translate(tanPlayer.getLang()))
                .setDescription(Lang.ADMIN_GUI_LANDMARK_DESC1.get())
                .setAction(event -> new PlayerOwnedLandmarksMenu(player, townData))
                .asGuiItem(player, langType);
    }
}
