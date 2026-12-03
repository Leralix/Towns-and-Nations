package org.tan.api.getters;

import org.bukkit.plugin.Plugin;
import org.tan.api.interfaces.requirement.TanLevelUpRequirementProvider;

/**
 * Lets other plugins add their own requirements to Towns and Nations actions.
 * <p>
 * Requirements added here are shown in the menu next to the built-in ones (green when fulfilled, red otherwise)
 * and the action is blocked while any of them is not fulfilled.
 */
public interface TanRequirementManager {

    /**
     * Register a provider of extra requirements for leveling up a territory (town, region or nation).
     * <p>
     * The provider is asked every time the level up button is displayed, for every territory and every level,
     * so it can decide which requirements apply (e.g. only towns, only from level 3).
     * Providers of disabled plugins are ignored.
     *
     * @param plugin   the plugin registering the provider
     * @param provider the provider
     */
    void registerLevelUpRequirement(Plugin plugin, TanLevelUpRequirementProvider provider);

    /**
     * Remove every requirement provider registered by a plugin.
     *
     * @param plugin the plugin that registered the providers
     */
    void unregisterAll(Plugin plugin);
}
