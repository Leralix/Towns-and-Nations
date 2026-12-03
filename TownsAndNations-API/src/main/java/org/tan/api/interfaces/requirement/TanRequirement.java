package org.tan.api.interfaces.requirement;

/**
 * A requirement defined by another plugin.
 * <p>
 * Both methods are called on the main thread, when the menu is built and again when the player clicks,
 * so they must be fast. Expensive checks (e.g. scanning blocks) should be computed asynchronously and cached.
 */
public interface TanRequirement {

    /**
     * @return the text displayed in the menu, without color (e.g. "Farms: 140/200").
     * Towns and Nations colors it green or red depending on {@link #isFulfilled()}.
     * Return null to hide the line.
     */
    String getDescription();

    /**
     * @return true if the requirement is fulfilled, false to block the action.
     */
    boolean isFulfilled();

    /**
     * Create a simple requirement from a text and a state.
     *
     * @param description the text displayed in the menu
     * @param fulfilled   true if the requirement is fulfilled
     * @return the requirement
     */
    static TanRequirement of(String description, boolean fulfilled) {
        return new TanRequirement() {
            @Override
            public String getDescription() {
                return description;
            }

            @Override
            public boolean isFulfilled() {
                return fulfilled;
            }
        };
    }
}
