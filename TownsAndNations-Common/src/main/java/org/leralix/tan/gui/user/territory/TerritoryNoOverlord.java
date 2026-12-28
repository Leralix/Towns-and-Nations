package org.leralix.tan.gui.user.territory;

import org.jetbrains.annotations.Nullable;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.gui.service.requirements.IndividualRequirement;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.Placeholder;

public class TerritoryNoOverlord extends IndividualRequirement {

    private final Territory territory;

    public TerritoryNoOverlord(Territory territory){
        this.territory = territory;
    }
    @Override
    public @Nullable Placeholder getLine() {
        return isInvalid() ?
                Lang.REQUIREMENT_NO_OVERLORD_NEGATIVE :
                Lang.REQUIREMENT_NO_OVERLORD_POSITIVE;
    }

    @Override
    public boolean isInvalid() {
        return territory.haveOverlord();
    }
}
