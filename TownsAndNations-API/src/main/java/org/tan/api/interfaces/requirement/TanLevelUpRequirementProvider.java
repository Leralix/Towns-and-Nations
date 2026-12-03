package org.tan.api.interfaces.requirement;

import java.util.Collection;

/**
 * Provides extra requirements for leveling up a territory.
 * Register it with {@link org.tan.api.getters.TanRequirementManager#registerLevelUpRequirement}.
 */
@FunctionalInterface
public interface TanLevelUpRequirementProvider {

    /**
     * Called on the main thread every time the level up button is displayed: keep it fast.
     *
     * @param context the territory and the level being reached
     * @return the requirements for this level up, or an empty collection if none apply
     */
    Collection<TanRequirement> getRequirements(TanLevelUpContext context);
}
