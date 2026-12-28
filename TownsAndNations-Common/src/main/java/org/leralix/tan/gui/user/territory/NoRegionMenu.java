package org.leralix.tan.gui.user.territory;

import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.entity.Player;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.territory.Town;
import org.leralix.tan.gui.BasicGui;
import org.leralix.tan.gui.cosmetic.IconKey;
import org.leralix.tan.gui.cosmetic.type.IconBuilder;
import org.leralix.tan.gui.scope.BrowseScope;
import org.leralix.tan.gui.service.requirements.LeaderRequirement;
import org.leralix.tan.gui.service.requirements.MissingTerritoryRequirement;
import org.leralix.tan.gui.service.requirements.MoneyRequirement;
import org.leralix.tan.gui.service.requirements.PermissionRequirement;
import org.leralix.tan.gui.user.MainMenu;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.listeners.chat.PlayerChatListenerStorage;
import org.leralix.tan.listeners.chat.events.CreateRegion;
import org.leralix.tan.storage.database.transactions.TransactionType;
import org.leralix.tan.utils.constants.Constants;
import org.leralix.tan.utils.text.TanChatUtils;

import static org.leralix.lib.data.SoundEnum.NOT_ALLOWED;

public class NoRegionMenu extends BasicGui {

    public NoRegionMenu(Player player) {
        super(player, Lang.HEADER_NO_REGION, 3);
        open();
    }

    @Override
    public void open() {
        gui.setItem(2, 3, getCreateRegionButton());
        gui.setItem(2, 7, getBrowseRegionsButton());
        gui.setItem(3, 1, createBackArrow(player, p -> new MainMenu(player), langType));

        gui.open(player);
    }

    private GuiItem getCreateRegionButton() {

        int regionCost = Constants.getRegionCost();

        IconBuilder iconBuilder = iconManager.get(IconKey.CREATE_REGION_ICON)
                .setName(Lang.GUI_REGION_CREATE.translate(tanPlayer))
                .setDescription(Lang.GUI_REGION_CREATE_DESC2.get())
                .setAction(_ -> {
                    if (!tanPlayer.hasTown()) {
                        TanChatUtils.message(player, Lang.PLAYER_NO_TOWN.translate(tanPlayer), NOT_ALLOWED);
                        return;
                    }

                    TanChatUtils.message(player, Lang.WRITE_IN_CHAT_NEW_REGION_NAME.translate(tanPlayer));
                    PlayerChatListenerStorage.register(player, langType, new CreateRegion(regionCost));
                });

        Town townOfPlayer = tanPlayer.getTown();
        if (townOfPlayer == null) {
            iconBuilder.setRequirements(new MissingTerritoryRequirement());
        } else {
            iconBuilder.setRequirements(
                    new MoneyRequirement(townOfPlayer, regionCost, TransactionType.TERRITORY_CREATION),
                    new PermissionRequirement(player, "tan.base.region.create"),
                    new LeaderRequirement(townOfPlayer, tanPlayer),
                    new TerritoryNoOverlord(townOfPlayer)
            );
        }

        return iconBuilder.asGuiItem(player, langType);
    }

    private GuiItem getBrowseRegionsButton() {
        return iconManager.get(IconKey.BROWSE_REGION_ICON)
                .setName(Lang.GUI_REGION_BROWSE.translate(tanPlayer))
                .setDescription(
                        Lang.GUI_REGION_BROWSE_DESC1.get(Integer.toString(TownsAndNations.getPlugin().getRegionStorage().getNumber())),
                        Lang.GUI_REGION_BROWSE_DESC2.get())
                .setAction(action -> new BrowseTerritoryMenu(player, null, BrowseScope.REGIONS, p -> open()))
                .asGuiItem(player, langType);

    }


}
