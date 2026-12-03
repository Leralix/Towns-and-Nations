package org.leralix.tan.listeners;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.events.newsletter.NewsletterStorage;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.storage.CurrentAttacksStorage;
import org.leralix.tan.storage.MinimapManager;
import org.leralix.tan.storage.stored.PlayerDataStorage;
import org.leralix.tan.storage.stored.json.PremiumStorage;
import org.leralix.tan.utils.graphic.PrefixUtil;
import org.leralix.tan.utils.graphic.TeamUtils;
import org.leralix.tan.utils.text.TanChatUtils;


public class PlayerJoinListener implements Listener {

    private final PlayerDataStorage playerDataStorage;
    private final CurrentAttacksStorage currentAttacksStorage;
    private final MinimapManager minimapManager;

    private final PremiumStorage premiumStorage;

    private final NewsletterStorage newsletterStorage;

    private final TeamUtils teamUtils;

    public PlayerJoinListener(PlayerDataStorage playerDataStorage, CurrentAttacksStorage currentAttacksStorage, MinimapManager minimapManager, PremiumStorage premiumStorage, NewsletterStorage newsletterStorage, TeamUtils teamUtils){
        this.teamUtils = teamUtils;
        this.newsletterStorage = newsletterStorage;
        this.premiumStorage = premiumStorage;
        this.playerDataStorage = playerDataStorage;
        this.currentAttacksStorage = currentAttacksStorage;
        this.minimapManager = minimapManager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        ITanPlayer tanPlayer = playerDataStorage.get(player);

        currentAttacksStorage.registerPlayer(player, tanPlayer);

        PrefixUtil.updatePrefix(player);

        teamUtils.setIndividualScoreBoard(player);
        LangType langType = tanPlayer.getLang();
        if(player.hasPermission("tan.debug") && !TownsAndNations.getPlugin().isLatestVersion()){
            TanChatUtils.message(tanPlayer, Lang.NEW_VERSION_AVAILABLE.get(TownsAndNations.getPlugin().getLatestVersion().toString()));
            TanChatUtils.message(tanPlayer, Lang.NEW_VERSION_AVAILABLE_2);
        }

        int nbNewsletterForPlayer = newsletterStorage.getNbUnreadNewsletterForPlayer(player, tanPlayer);
        if (nbNewsletterForPlayer > 0) {
            TanChatUtils.message(player, Lang.NEWSLETTER_STRING.translate(langType) + Lang.NEWSLETTER_GREETING.get(Integer.toString(nbNewsletterForPlayer)).translate(langType));
            TextComponent message = new TextComponent(Lang.CLICK_TO_OPEN_NEWSLETTER.translate(langType));
            message.setColor(ChatColor.GOLD);
            message.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tan newsletter"));
            player.spigot().sendMessage(message);
        }

        Bukkit.getScheduler().runTaskAsynchronously(TownsAndNations.getPlugin(), () -> {
            premiumStorage.isPremium(player.getName());
        });

        //Used to reset /tan minimap
        minimapManager.removePlayer(player.getUniqueId());
    }
}
