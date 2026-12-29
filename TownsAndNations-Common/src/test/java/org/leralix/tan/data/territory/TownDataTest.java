package org.leralix.tan.data.territory;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;
import org.leralix.tan.BasicTest;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.rank.RankData;
import org.leralix.tan.data.upgrade.TerritoryStats;
import org.leralix.tan.data.upgrade.rewards.numeric.TownPlayerCap;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

class TownDataTest extends BasicTest {


    @Test
    void createTown(){
        ITanPlayer tanPlayer = playerDataStorage.get(server.addPlayer());
        TownData townData = new TownData("T1", "testTown", tanPlayer);

        assertEquals("T1", townData.getID());
        assertEquals("testTown", townData.getName());
        assertEquals(tanPlayer, townData.getLeaderData());
        assertEquals(0, townData.getBalance());
        assertEquals(0, townData.getHierarchyRank());
        assertEquals(tanPlayer.getTownRankID(), townData.getDefaultRankID());
    }

    @Test
    void addRank(){
        ITanPlayer tanPlayer = playerDataStorage.get(server.addPlayer());
        Town townData = townStorage.newTown("testTown", tanPlayer);

        assertEquals(townData.getTownDefaultRank(), tanPlayer.getTownRank());

        RankData newRank = townData.registerNewRank("Knight");
        newRank.incrementLevel();
        townData.setPlayerRank(tanPlayer, newRank);

        assertEquals(2, newRank.getLevel());
        assertEquals("Knight", newRank.getName());
        assertEquals(0, townData.getTownDefaultRank().getNumberOfPlayer());
        assertEquals(1, newRank.getNumberOfPlayer());
        assertEquals(2, townData.getRanks().size());
        assertEquals(newRank, tanPlayer.getTownRank());
    }

    @Test
    void deleteTownWithPlayers(){
        ITanPlayer tanPlayer = playerDataStorage.get(server.addPlayer());
        ITanPlayer tanPlayer2 = playerDataStorage.get(server.addPlayer());
        Town townData = townStorage.newTown("testTown", tanPlayer);

        assertEquals(1, townData.getPlayerIDList().size());
        assertEquals(townData.getID(), tanPlayer.getTownId());
        assertTrue(townData.getTownDefaultRank().getPlayersID().contains(tanPlayer.getID()));

        townData.addPlayer(tanPlayer2);

        assertEquals(2, townData.getPlayerIDList().size());
        assertEquals(townData.getID(), tanPlayer2.getTownId());
        assertTrue(townData.getTownDefaultRank().getPlayersID().contains(tanPlayer2.getID()));

        townData.delete();
        Town otherTownData = townStorage.newTown("townToShowPlayerRank");

        assertNull(tanPlayer.getTownId());
        assertNull(tanPlayer2.getTownId());
        assertNull(tanPlayer.getRankID(otherTownData));
        assertNull(tanPlayer2.getRankID(otherTownData));
    }

    @Test
    void createGhostTown(){
        Town townData = townStorage.newTown("ghost town");

        assertEquals(0, townData.getITanPlayerList().size());
        assertEquals(0, townData.getBalance());
        assertEquals(0, townData.getDefaultRank().getNumberOfPlayer());
        assertEquals(Material.SKELETON_SKULL, townData.getIcon().getType());
    }

    @Test
    void townIsFullWhenNextPlayerExceedsCapacity() {
        TownData townData = spy(new TownData("T1", "testTown"));
        TerritoryStats territoryStats = mock(TerritoryStats.class);
        when(townData.getNewLevel()).thenReturn(territoryStats);
        when(territoryStats.getStat(TownPlayerCap.class)).thenReturn(new TownPlayerCap(1, false));

        assertFalse(townData.isFull());

        townData.getPlayerIDList().add(UUID.randomUUID());

        assertTrue(townData.isFull());
    }
}