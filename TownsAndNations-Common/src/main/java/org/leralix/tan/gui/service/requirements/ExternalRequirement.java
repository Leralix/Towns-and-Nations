package org.leralix.tan.gui.service.requirements;

import org.bukkit.plugin.Plugin;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.Placeholder;
import org.leralix.tan.lang.PlaceholderLang;
import org.tan.api.interfaces.requirement.TanRequirement;

import java.util.logging.Level;

/**
 * Wraps a requirement given by another plugin through the API.
 * If the other plugin throws, the requirement is considered not fulfilled, to stay on the safe side.
 */
public class ExternalRequirement extends IndividualRequirement {

    private final Plugin plugin;
    private final TanRequirement requirement;

    public ExternalRequirement(Plugin plugin, TanRequirement requirement) {
        this.plugin = plugin;
        this.requirement = requirement;
    }

    @Override
    public Placeholder getLine() {
        String description;
        try {
            description = requirement.getDescription();
        } catch (RuntimeException e) {
            logError(e);
            return null;
        }
        if (description == null) {
            return null;
        }
        PlaceholderLang text = PlaceholderLang.of(description);
        if (isInvalid()) {
            return Lang.REQUIREMENT_EXTERNAL_NEGATIVE.get(text);
        }
        return Lang.REQUIREMENT_EXTERNAL_POSITIVE.get(text);
    }

    @Override
    public boolean isInvalid() {
        try {
            return !requirement.isFulfilled();
        } catch (RuntimeException e) {
            logError(e);
            return true;
        }
    }

    private void logError(RuntimeException e) {
        TownsAndNations.getPlugin().getLogger().log(Level.WARNING,
                "Requirement from " + plugin.getName() + " failed", e);
    }
}
