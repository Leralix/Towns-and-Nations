package org.leralix.tan.api.internal.managers;

import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.gui.service.requirements.ExternalRequirement;
import org.leralix.tan.gui.service.requirements.IndividualRequirement;
import org.tan.api.getters.TanRequirementManager;
import org.tan.api.interfaces.requirement.TanLevelUpContext;
import org.tan.api.interfaces.requirement.TanLevelUpRequirementProvider;
import org.tan.api.interfaces.requirement.TanRequirement;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;

/**
 * Stores the requirements added by other plugins.
 */
public class RequirementManager implements TanRequirementManager {

    private static RequirementManager instance;

    private final List<Registration> levelUpProviders = new CopyOnWriteArrayList<>();

    private record Registration(Plugin plugin, TanLevelUpRequirementProvider provider) {
    }

    public static RequirementManager getInstance() {
        if (instance == null) {
            instance = new RequirementManager();
        }
        return instance;
    }

    @Override
    public void registerLevelUpRequirement(Plugin plugin, TanLevelUpRequirementProvider provider) {
        if (plugin == null || provider == null) {
            throw new IllegalArgumentException("plugin and provider cannot be null");
        }
        levelUpProviders.add(new Registration(plugin, provider));
    }

    @Override
    public void unregisterAll(Plugin plugin) {
        levelUpProviders.removeIf(registration -> registration.plugin().equals(plugin));
    }

    /**
     * Collect the requirements of every registered provider for a level up.
     * A failing provider is logged and skipped, so it never breaks the menu.
     */
    public List<IndividualRequirement> getLevelUpRequirements(Territory territory, int currentLevel, Player viewer) {
        List<IndividualRequirement> result = new ArrayList<>();
        if (levelUpProviders.isEmpty()) {
            return result;
        }
        TanLevelUpContext context = new TanLevelUpContext(territory, currentLevel, currentLevel + 1, viewer);
        for (Registration registration : levelUpProviders) {
            if (registration.plugin().isEnabled()) {
                collect(registration, context, result);
            }
        }
        return result;
    }

    private static void collect(Registration registration, TanLevelUpContext context, List<IndividualRequirement> result) {
        Collection<TanRequirement> requirements;
        try {
            requirements = registration.provider().getRequirements(context);
        } catch (RuntimeException e) {
            TownsAndNations.getPlugin().getLogger().log(Level.WARNING,
                    "Level up requirement provider from " + registration.plugin().getName() + " failed", e);
            return;
        }
        if (requirements == null) {
            return;
        }
        for (TanRequirement requirement : requirements) {
            if (requirement != null) {
                result.add(new ExternalRequirement(registration.plugin(), requirement));
            }
        }
    }
}
