package org.leralix.tan.war.wargoals;

import org.bukkit.Material;
import org.jspecify.annotations.Nullable;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.gui.cosmetic.IconManager;
import org.leralix.tan.gui.cosmetic.type.IconBuilder;
import org.leralix.tan.lang.FilledLang;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.lang.Placeholder;
import org.tan.api.interfaces.war.wargoals.TanWargoal;

import java.util.List;

public abstract class WarGoal implements TanWargoal {

    /**
     * Used for serialization
     */
    private final String type;

    protected WarGoal(){
        this.type = this.getClass().getSimpleName();
    }

    public abstract IconBuilder getIcon(IconManager iconManager, LangType langType);

    public abstract String getDisplayName(LangType langType);

    public abstract void applyWarGoal(Territory winner, Territory loser);

    protected IconBuilder buildIcon(IconManager iconManager, Material material, List<FilledLang> description, LangType langType){
        return iconManager.get(material)
                .setName(getDisplayName(langType))
                .setDescription(description)
                .setClickToAcceptMessage(Lang.GUI_GENERIC_RIGHT_CLICK_TO_DELETE);
    }

    public abstract @Nullable Placeholder getCurrentDesc();

}
