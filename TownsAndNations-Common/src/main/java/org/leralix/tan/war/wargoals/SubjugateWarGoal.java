package org.leralix.tan.war.wargoals;

import org.leralix.tan.TownsAndNations;
import org.leralix.tan.gui.cosmetic.IconManager;
import org.bukkit.Material;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.events.events.TerritoryVassalForcedInternalEvent;
import org.leralix.tan.gui.cosmetic.type.IconBuilder;
import org.leralix.tan.lang.FilledLang;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.lang.Placeholder;
import org.leralix.tan.utils.gameplay.TerritoryUtil;
import org.tan.api.interfaces.war.wargoals.TanSubjugateWargoal;

import java.util.ArrayList;
import java.util.List;

public class SubjugateWarGoal extends WarGoal implements TanSubjugateWargoal {

    private final String attackingTerritoryId;
    private final String territoryToSubjugateId;

    public SubjugateWarGoal(Territory attackingTerritory, Territory territoryToSubjugate) {
        this.attackingTerritoryId = attackingTerritory.getID();
        this.territoryToSubjugateId = territoryToSubjugate.getID();
    }

    @Override
    public IconBuilder getIcon(IconManager iconManager, LangType langType) {

        List<FilledLang> description = new ArrayList<>();
        description.add(Lang.SUBJUGATE_WAR_GOAL_DESC.get());
        description.add(Lang.SUBJUGATE_WAR_GOAL_DESC1.get());

        return buildIcon(iconManager, Material.IRON_CHAIN, description, langType);
    }

    @Override
    public String getDisplayName(LangType langType) {
        return Lang.SUBJUGATE_WAR_GOAL.translate(langType);
    }

    @Override
    public void applyWarGoal(Territory winner, Territory territoryToSubjugate) {
        if (territoryToSubjugate == null || winner == null)
            return;

        if (territoryToSubjugate.haveOverlord()) {
            territoryToSubjugate.removeOverlord();
        }
        territoryToSubjugate.setOverlord(winner);

        TownsAndNations.getPlugin().getEventManager().callEvent(new TerritoryVassalForcedInternalEvent(
                territoryToSubjugate,
                winner
        ));
    }

    @Override
    public Placeholder getCurrentDesc() {
        Territory attackingTerritory = TerritoryUtil.getTerritory(attackingTerritoryId);
        Territory territoryToSubjugate = TerritoryUtil.getTerritory(territoryToSubjugateId);
        if(attackingTerritory != null && territoryToSubjugate != null){
            return Lang.GUI_WARGOAL_SUBJUGATE_WAR_GOAL_RESULT.get(territoryToSubjugate.getColoredName(), attackingTerritory.getColoredName());
        }
        return null;
    }

}
