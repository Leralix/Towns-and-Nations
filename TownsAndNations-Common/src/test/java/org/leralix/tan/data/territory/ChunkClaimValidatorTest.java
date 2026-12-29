package org.leralix.tan.data.territory;

import org.bukkit.Chunk;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.leralix.tan.data.chunk.IClaimedChunk;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.rank.RolePermission;
import org.leralix.tan.data.upgrade.ChunkLimit;
import org.leralix.tan.data.upgrade.TerritoryStats;
import org.leralix.tan.data.upgrade.rewards.list.BiomeStat;
import org.leralix.tan.storage.ClaimBlacklistStorage;
import org.leralix.tan.storage.stored.ClaimStorage;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ChunkClaimValidatorTest {

    private ClaimStorage claimStorage;
    private ClaimBlacklistStorage claimBlacklistStorage;
    private Territory territory;
    private ITanPlayer tanPlayer;
    private Chunk chunk;
    private IClaimedChunk chunkData;
    private ChunkClaimValidator validator;

    @BeforeEach
    void setUp() {
        claimStorage = mock(ClaimStorage.class);
        claimBlacklistStorage = mock(ClaimBlacklistStorage.class);
        territory = mock(Territory.class);
        tanPlayer = mock(ITanPlayer.class);
        chunk = mock(Chunk.class);
        chunkData = mock(IClaimedChunk.class);
        validator = new ChunkClaimValidator(claimStorage, claimBlacklistStorage);

        TerritoryStats territoryStats = mock(TerritoryStats.class);
        BiomeStat biomeStat = mock(BiomeStat.class);

        when(claimBlacklistStorage.cannotBeClaimed(chunk)).thenReturn(false);
        when(territory.doesPlayerHavePermission(tanPlayer, RolePermission.CLAIM_CHUNK)).thenReturn(true);
        when(territory.getNewLevel()).thenReturn(territoryStats);
        when(territoryStats.getStat(BiomeStat.class)).thenReturn(biomeStat);
        when(biomeStat.canClaimBiome(chunk)).thenReturn(true);
        when(territory.getChunkLimit()).thenReturn(ChunkLimit.of(1));
        when(territory.getClaimCost()).thenReturn(0);
        when(territory.getBalance()).thenReturn(0.0);
        when(claimStorage.get(chunk)).thenReturn(chunkData);
        when(chunkData.canTerritoryClaim(territory)).thenReturn(true);
    }

    @Test
    void resultingChunkCountEqualToLimitIsAllowed() {
        when(territory.getNumberOfClaimedChunk()).thenReturn(0);

        ClaimChunkValidationResult result = validator.validate(territory, tanPlayer, chunk, true);

        assertTrue(result.isSuccess());
    }

    @Test
    void currentChunkCountAtLimitIsRejectedBeforeCheckingCost() {
        when(territory.getNumberOfClaimedChunk()).thenReturn(1);

        ClaimChunkValidationResult result = validator.validate(territory, tanPlayer, chunk, true);

        assertFalse(result.isSuccess());
        verify(territory, never()).getClaimCost();
    }
}
