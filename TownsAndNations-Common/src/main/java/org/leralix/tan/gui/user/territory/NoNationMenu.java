package org.leralix.tan.gui.user.territory;

import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.entity.Player;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.territory.Region;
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
import org.leralix.tan.listeners.chat.events.CreateNation;
import org.leralix.tan.storage.database.transactions.TransactionType;
import org.leralix.tan.utils.constants.Constants;
import org.leralix.tan.utils.text.TanChatUtils;

public class NoNationMenu extends BasicGui {

    public NoNationMenu(Player player) {
        super(player, Lang.HEADER_NO_NATION, 3);
        open();
    }

    @Override
    public void open() {
        gui.setItem(2, 3, getCreateNationButton());
        gui.setItem(2, 7, getBrowseNationsButton());
        gui.setItem(3, 1, createBackArrow(player, p -> new MainMenu(player), langType));
        gui.open(player);
    }

    private GuiItem getCreateNationButton() {
        int nationCost = Constants.getNationCost();

        IconBuilder iconBuilder = iconManager.get(IconKey.CREATE_NATION_ICON)
                .setName(Lang.GUI_NATION_CREATE.translate(tanPlayer))
                .setDescription(Lang.GUI_NATION_CREATE_DESC2.get())
                .setAction(action -> {
                    TanChatUtils.message(player, Lang.WRITE_IN_CHAT_NEW_NATION_NAME.translate(tanPlayer));
                    PlayerChatListenerStorage.register(player, langType, new CreateNation(nationCost));
                });


        Region regionOfPlayer = tanPlayer.getRegion();
        if (regionOfPlayer == null) {
            iconBuilder.setRequirements(new MissingTerritoryRequirement());
        } else {
            iconBuilder.setRequirements(
                    new MoneyRequirement(regionOfPlayer, nationCost, TransactionType.TERRITORY_CREATION),
                    new PermissionRequirement(player, "tan.base.nation.create"),
                    new LeaderRequirement(regionOfPlayer, tanPlayer),
                    new TerritoryNoOverlord(regionOfPlayer)
            );
        }

        return iconBuilder.asGuiItem(player, langType);
    }

    private GuiItem getBrowseNationsButton() {
        return iconManager.get(IconKey.BROWSE_NATION_ICON)
                .setName(Lang.GUI_NATION_BROWSE.translate(tanPlayer))
                .setDescription(
                        Lang.GUI_NATION_BROWSE_DESC1.get(Integer.toString(TownsAndNations.getPlugin().getNationStorage().getNumber())),
                        Lang.GUI_NATION_BROWSE_DESC2.get()
                )
                .setAction(action -> new BrowseTerritoryMenu(player, null, BrowseScope.NATIONS, p -> open()))
                .asGuiItem(player, langType);
    }
}
