package org.leralix.tan.gui.user.property;

import org.leralix.tan.TownsAndNations;
import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.entity.Player;
import org.leralix.lib.data.SoundEnum;
import org.leralix.tan.data.building.property.PropertyData;
import org.leralix.tan.data.territory.Town;
import org.leralix.tan.data.territory.rank.RolePermission;
import org.leralix.tan.data.upgrade.rewards.numeric.PropertyCap;
import org.leralix.tan.gui.IteratorGUI;
import org.leralix.tan.gui.cosmetic.IconKey;
import org.leralix.tan.gui.service.requirements.IndividualRequirement;
import org.leralix.tan.gui.service.requirements.RankPermissionRequirement;
import org.leralix.tan.gui.user.player.PlayerMenu;
import org.leralix.tan.lang.FilledLang;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.listeners.interact.events.property.CreatePlayerPropertyEvent;
import org.leralix.tan.utils.text.TanChatUtils;

import java.util.ArrayList;
import java.util.List;

public class PlayerPropertiesMenu extends IteratorGUI {

    public PlayerPropertiesMenu(Player player){
        super(player, Lang.HEADER_PLAYER_PROPERTIES, 3);
    }


    @Override
    public void open() {

        iterator(getProperties(), p -> new PlayerMenu(player).open());

        gui.setItem(3, 5, getNewPropertyButton());

        gui.open(player);
    }

    private GuiItem getNewPropertyButton() {

        List<FilledLang> description = new ArrayList<>();
        List<IndividualRequirement> requirements = new ArrayList<>();
        if(tanPlayer.hasTown()){
            Town townData = tanPlayer.getTown();

            double costPerBlock = townData.getTaxOnCreatingProperty();

            if(costPerBlock > 0) {
                description.add(Lang.GUI_PROPERTY_COST_PER_BLOCK.get(Double.toString(costPerBlock)));
            }
            requirements.add(townData.getNewLevel().getStat(PropertyCap.class).getRequirement(townData));
            requirements.add(new RankPermissionRequirement(townData, tanPlayer, RolePermission.CREATE_PROPERTY));
        }
        else {
            description.add(Lang.PLAYER_NO_TOWN.get());
        }



        return iconManager.get(IconKey.CREATE_NEW_PROPERTY_ICON)
                .setName(Lang.GUI_PLAYER_NEW_PROPERTY.translate(tanPlayer))
                .setDescription(description)
                .setRequirements(requirements)
                .setAction(event -> {
                    if(!tanPlayer.hasTown()){
                        TanChatUtils.message(player, Lang.PLAYER_NO_TOWN.translate(tanPlayer), SoundEnum.NOT_ALLOWED);
                        return;
                    }

                    TanChatUtils.message(player, Lang.PLAYER_RIGHT_CLICK_2_POINTS_TO_CREATE_PROPERTY.translate(langType));
                    TownsAndNations.getPlugin().getRightClickListener().register(player, langType, new CreatePlayerPropertyEvent(player, tanPlayer, tanPlayer.getTown()));
                    player.closeInventory();
                })
                .asGuiItem(player, langType);
    }

    private List<GuiItem> getProperties() {
        List<GuiItem> guiItems = new ArrayList<>();
        for (PropertyData propertyData : tanPlayer.getProperties()){


            guiItems.add(
                    iconManager.get(propertyData.getIcon())
                            .setName(propertyData.getName())
                            .setDescription(propertyData.getBasicDescription())
                            .setAction(event -> new PlayerPropertyManager(player, propertyData, p -> open()))
                            .asGuiItem(player, langType)
            );
        }
        return guiItems;
    }
}
