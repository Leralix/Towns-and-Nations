package org.leralix.tan.war.wargoals;

import org.leralix.tan.gui.cosmetic.IconManager;
import org.bukkit.Material;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.building.fort.Fort;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.gui.cosmetic.type.IconBuilder;
import org.leralix.tan.lang.FilledLang;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.lang.Placeholder;
import org.tan.api.interfaces.buildings.TanFort;
import org.tan.api.interfaces.war.wargoals.TanCaptureFortWargoal;

import java.util.ArrayList;
import java.util.List;

public class CaptureFortWarGoal extends WarGoal implements TanCaptureFortWargoal {

    private final String fortToCaptureID;

    public CaptureFortWarGoal(Fort fortToCapture) {
        super();
        this.fortToCaptureID = fortToCapture.getID();
    }

    private Fort getFort() {
        return TownsAndNations.getPlugin().getFortStorage().getFort(fortToCaptureID);
    }

    @Override
    public IconBuilder getIcon(IconManager iconManager, LangType langType) {

        List<FilledLang> description = new ArrayList<>();
        description.add(Lang.CAPTURE_FORT_WAR_GOAL_DESC.get());
        description.add(Lang.CAPTURE_FORT_WAR_GOAL_DESC1.get(getFort().getName()));

        return buildIcon(iconManager, Material.IRON_BLOCK, description, langType);
    }

    @Override
    public String getDisplayName(LangType langType) {
        return Lang.CONQUER_WAR_GOAL.translate(langType);
    }

    @Override
    public void applyWarGoal(Territory winner, Territory looser) {

        Fort fort = getFort();
        fort.setOwner(winner);
        winner.addOwnedFort(fort);
        looser.removeOwnedFort(fort);
    }

    @Override
    public Placeholder getCurrentDesc() {
        return Lang.CAPTURE_FORT_WAR_GOAL_DESC1.get(getFort().getName());
    }

    @Override
    public TanFort getFortToCapture() {
        return getFort();
    }
}
