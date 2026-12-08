package org.leralix.tan.gui.scope;

import org.leralix.tan.lang.Lang;

public enum BrowseScope implements DisplayableEnum {

    ALL(Lang.BROWSE_ALL_NAME),
    TOWNS(Lang.BROWSE_TOWNS_NAME),
    REGIONS(Lang.BROWSE_REGIONS_NAME),
    NATIONS(Lang.BROWSE_NATIONS_NAME);

    private final Lang name;

    BrowseScope(Lang name) {
        this.name = name;
    }

    @Override
    public Lang getDisplayName() {
        return name;
    }
}
