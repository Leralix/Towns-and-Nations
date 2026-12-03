package org.leralix.tan.listeners.chat;

import org.leralix.tan.listeners.interact.RightClickListener;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.junit.jupiter.api.Test;
import org.leralix.tan.BasicTest;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.lang.Lang;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;

class ChatListenerTest extends BasicTest {


    @Test
    void playerTypedCancel(){

        Player player = server.addPlayer();
        ITanPlayer playerData = playerDataStorage.get(player);
        ChatListenerEvent mockedChatListenerEvent = mock(ChatListenerEvent.class);
        PlayerChatListenerStorage.register(player, playerData.getLang(), mockedChatListenerEvent);
        var asyncPlayerChatEvent = new AsyncPlayerChatEvent(false, player, Lang.CANCEL_WORD.translate(langType), Set.of() );
        ChatListener chatListener = new ChatListener(playerDataStorage, new RightClickListener(playerDataStorage));

        chatListener.checkForCancelWord(asyncPlayerChatEvent);

        assertFalse(PlayerChatListenerStorage.contains(player));
    }


}