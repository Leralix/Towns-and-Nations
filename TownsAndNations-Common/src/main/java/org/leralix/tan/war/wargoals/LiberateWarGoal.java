package org.leralix.tan.war.wargoals;

import org.leralix.tan.gui.cosmetic.IconManager;
import org.bukkit.Material;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.gui.cosmetic.type.IconBuilder;
import org.leralix.tan.lang.FilledLang;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.lang.Placeholder;
import org.leralix.tan.utils.gameplay.TerritoryUtil;
import org.tan.api.interfaces.war.wargoals.TanLiberateWargoal;

import java.util.ArrayList;
import java.util.List;

public class LiberateWarGoal extends WarGoal implements TanLiberateWargoal {

    private final String territoryToLiberateID;

    public LiberateWarGoal(Territory territoryToLiberate) {
        this.territoryToLiberateID = territoryToLiberate.getID();
    }

    @Override
    public IconBuilder getIcon(IconManager iconManager, LangType langType) {

        List<FilledLang> description = new ArrayList<>();
        description.add(Lang.LIBERATE_SUBJECT_WAR_GOAL_DESC.get());
        description.add(Lang.LIBERATE_SUBJECT_WAR_GOAL_DESC1.get(getTerritoryToLiberate().getName()));

        return buildIcon(iconManager, Material.LANTERN, description, langType);
    }

    @Override
    public String getDisplayName(LangType langType) {
        return Lang.LIBERATE_SUBJECT_WAR_GOAL.translate(langType);
    }

    @Override
    public void applyWarGoal(Territory winner, Territory loser) {
        if(!getTerritoryToLiberate().haveOverlord()){
            return;
        }
        getTerritoryToLiberate().removeOverlord();
    }

    @Override
    public Placeholder getCurrentDesc() {
        if(getTerritoryToLiberate() == null)
            return null;
        return Lang.GUI_WARGOAL_LIBERATE_WAR_GOAL_RESULT.get(getTerritoryToLiberate().getName());
    }

    @Override
    public Territory getTerritoryToLiberate() {
        return TerritoryUtil.getTerritory(territoryToLiberateID);
    }
}
