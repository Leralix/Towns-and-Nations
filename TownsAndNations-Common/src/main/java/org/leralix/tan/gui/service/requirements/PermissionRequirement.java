package org.leralix.tan.gui.service.requirements;

import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.Placeholder;

public class PermissionRequirement extends IndividualRequirement {

    private final Player player;
    private final String permission;

    public PermissionRequirement(Player player, String permission) {
        this.player = player;
        this.permission = permission;
    }

    @Override
    public @Nullable Placeholder getLine() {
        return isInvalid() ?
                Lang.REQUIREMENT_PERMISSION_MISSING :
                Lang.REQUIREMENT_PERMISSION_OK;
    }

    @Override
    public boolean isInvalid() {
        return !player.hasPermission(permission);
    }
}
