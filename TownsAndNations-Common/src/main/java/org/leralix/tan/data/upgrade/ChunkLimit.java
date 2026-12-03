package org.leralix.tan.data.upgrade;

/**
 * Effective chunk limit of a territory, combining the fixed {@link org.leralix.tan.data.upgrade.rewards.numeric.ChunkCap}
 * and the {@link org.leralix.tan.data.upgrade.rewards.numeric.ChunkCapPerPlayer} multiplied by the number of members.
 * Use {@link org.leralix.tan.data.territory.Territory#getChunkLimit()} to obtain it.
 *
 * @param maxAmount   the maximum number of chunks. Meaningless if {@code unlimited} is true.
 * @param unlimited   true if the territory can claim an unlimited number of chunks.
 */
public record ChunkLimit(int maxAmount, boolean unlimited) {

    public static ChunkLimit ofUnlimited() {
        return new ChunkLimit(0, true);
    }

    public static ChunkLimit of(int maxAmount) {
        return new ChunkLimit(maxAmount, false);
    }

    /**
     * Same semantic as {@link org.leralix.tan.data.upgrade.rewards.numeric.NumericStat#canDoAction(int)}
     */
    public boolean canDoAction(int value) {
        return unlimited || value <= maxAmount;
    }

    /**
     * @param numberOfClaimedChunks the current number of claimed chunks
     * @return true if the territory has claimed more chunks than allowed.
     */
    public boolean isExceeded(int numberOfClaimedChunks) {
        return !unlimited && numberOfClaimedChunks > maxAmount;
    }

    /**
     * Ratio between claimed chunks and the limit, used by the {@code INCREASE_UPKEEP} strategy.
     * @param numberOfClaimedChunks the current number of claimed chunks
     * @return 1 if the limit is not exceeded, the overextension ratio otherwise. Never infinite.
     */
    public double getOverextensionRatio(int numberOfClaimedChunks) {
        if (!isExceeded(numberOfClaimedChunks)) {
            return 1;
        }
        return (double) numberOfClaimedChunks / Math.max(1, maxAmount);
    }

    /**
     * @return the max amount as a string, or "∞" if unlimited.
     */
    public String getDisplayedMaxAmount() {
        return unlimited ? "∞" : Integer.toString(maxAmount);
    }
}
