package org.leralix.tan.commands.admin;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.leralix.lib.SphereLib;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.storage.SudoPlayerStorage;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;


public class SudoPlayerTest {

    private ServerMock server;

    private PlayerMock playerMock;
    private SudoPlayerStorage sudoPlayerStorage;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();

        MockBukkit.load(SphereLib.class);
        sudoPlayerStorage = MockBukkit.load(TownsAndNations.class).getSudoPlayerStorage();


        playerMock = server.addPlayer("TestPlayer");
        playerMock.setOp(true);
    }

    @Test
    void standardUse() {

        assertFalse(sudoPlayerStorage.isSudoPlayer(playerMock));

        server.dispatchCommand(playerMock, "tanadmin sudo");

        assertTrue(sudoPlayerStorage.isSudoPlayer(playerMock));
    }

    @Test
    void OtherPlayerUser() {

        PlayerMock secondPlayerMock = server.addPlayer("SecondTestPlayer");

        server.dispatchCommand(playerMock, "tanadmin sudo " + secondPlayerMock.getName());


        assertFalse(sudoPlayerStorage.isSudoPlayer(playerMock));
        assertTrue(sudoPlayerStorage.isSudoPlayer(secondPlayerMock));
    }

    @AfterEach
    public void tearDown()
    {
        MockBukkit.unmock();
    }
}
