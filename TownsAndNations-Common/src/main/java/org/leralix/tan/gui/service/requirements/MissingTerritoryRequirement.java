package org.leralix.tan.gui.service.requirements;

import org.jetbrains.annotations.Nullable;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.Placeholder;

public class MissingTerritoryRequirement extends IndividualRequirement {


    @Override
    public @Nullable Placeholder getLine() {
        return Lang.REQUIREMENT_MISSING_TERRITORY;
    }

    @Override
    public boolean isInvalid() {
        return true;
    }
}
