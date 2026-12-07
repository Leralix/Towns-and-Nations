package org.leralix.tan.gui.user.territory;

import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.gui.BasicGui;
import org.leralix.tan.gui.IteratorGUI;
import org.leralix.tan.gui.cosmetic.IconKey;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.war.War;
import org.leralix.tan.war.info.WarRole;
import org.leralix.tan.war.wargoals.WarGoal;

import java.util.ArrayList;
import java.util.List;

public class SelectWarGoals extends IteratorGUI {

    private final Territory territoryData;
    private final War war;
    private final WarRole warRole;
    private final BasicGui returnGui;

    public SelectWarGoals(Player player, Territory territoryData, War war, WarRole warRole, BasicGui returnGui) {
        super(player, Lang.HEADER_SELECT_WARGOAL, 3);
        this.territoryData = territoryData;
        this.war = war;
        this.warRole = warRole;
        this.returnGui = returnGui;
        open();
    }


    @Override
    public void open() {
        iterator(getWarGoals(), p -> returnGui.open());

        gui.setItem(3, 5, getNewWarGoalButton());

        gui.open(player);
    }

    private @NotNull GuiItem getNewWarGoalButton() {
        return iconManager.get(IconKey.NEW_WAR_GOAL_ICON)
                .setName(Lang.GUI_ADD_WAR_GOAL.translate(langType))
                .setClickToAcceptMessage(Lang.GUI_GENERIC_CLICK_TO_PROCEED)
                .setAction(action -> new ChooseWarGoal(player, territoryData, war, warRole, this))
                .asGuiItem(player, langType);
    }


    private List<GuiItem> getWarGoals() {

        List<GuiItem> items = new ArrayList<>();
        for(WarGoal goal : war.getGoals(warRole)) {
            items.add(goal.getIcon(iconManager, langType)
                    .setAction(event -> {
                        if(event.isRightClick()){
                            war.removeGoal(warRole, goal);
                            open();
                        }
                    })
                    .asGuiItem(player, langType));
        }
        return items;
    }
}
