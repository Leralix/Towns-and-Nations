package org.leralix.tan.data.upgrade.rewards.numeric;

import org.leralix.tan.data.upgrade.rewards.AggregatableStat;
import org.leralix.tan.lang.Lang;

import java.util.List;

public class ChunkCapPerPlayer extends NumericStat implements AggregatableStat<ChunkCapPerPlayer> {

    /**
     * Default constructor
     * Needed to create an empty stat. Do not remove
     */
    @SuppressWarnings("unused")
    public ChunkCapPerPlayer() {
        super(0, false);
    }

    public ChunkCapPerPlayer(int maxAmount, boolean isUnlimited) {
        super(maxAmount, isUnlimited);
    }

    public String getMaxNumberOfChunks() {
        return Integer.toString(maxAmount);
    }

    @Override
    public ChunkCapPerPlayer aggregate(List<ChunkCapPerPlayer> stats) {

        int totalCap = 0;
        for (ChunkCapPerPlayer stat : stats) {
            totalCap += stat.maxAmount;
        }
        return new ChunkCapPerPlayer(totalCap, false);
    }

    @Override
    public ChunkCapPerPlayer scale(int factor) {
        return new ChunkCapPerPlayer(maxAmount * factor, isUnlimited);
    }

    @Override
    public Lang getStatName() {
        return Lang.CHUNK_CAP_PER_PLAYER;
    }
}
