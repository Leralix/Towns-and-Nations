package org.leralix.tan.events.newsletter;

import org.leralix.tan.gui.cosmetic.IconManager;
import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.timezone.TimeZoneManager;
import org.leralix.tan.events.newsletter.dao.NewsletterDAO;
import org.leralix.tan.events.newsletter.news.Newsletter;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.storage.stored.PlayerDataStorage;
import org.leralix.tan.utils.constants.Constants;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

public class NewsletterStorage {

    private final NewsletterDAO newsletterDAO;

    private final PlayerDataStorage playerDataStorage;

    private final IconManager iconManager;

    public NewsletterStorage(DataSource dataSource, PlayerDataStorage playerDataStorage, TimeZoneManager timeZoneManager, IconManager iconManager) {
        this.iconManager = iconManager;
        this.newsletterDAO = new NewsletterDAO(dataSource, timeZoneManager);
        this.playerDataStorage = playerDataStorage;
    }


    public NewsletterDAO getNewsletterDAO() {
        return newsletterDAO;
    }

    public void register(Newsletter newsletter) {

        EventScope scope = Constants.getNewsletterScopeConfig().getConfig().get(newsletter.getType()).broadcast();
        if (scope != EventScope.NONE) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                ITanPlayer tanPlayer = playerDataStorage.get(player.getUniqueId());
                if (scope == EventScope.CONCERNED && newsletter.shouldShowToPlayer(tanPlayer)) {
                    newsletter.broadcastConcerned(player, tanPlayer);
                } else if (scope == EventScope.ALL) {
                    newsletter.broadcast(player, tanPlayer);
                }
            }
        }

        try {
            newsletterDAO.save(newsletter);
        } catch (Exception e) {
            TownsAndNations.getPlugin().getLogger().warning("Error while saving newsletter: " + e.getMessage());
        }
    }

    public List<GuiItem> getNewsletterForPlayer(Player player, ITanPlayer playerData, NewsletterScope scope, Consumer<Player> onClick, LangType langType) {
        List<GuiItem> guis = new ArrayList<>();

        List<Newsletter> newsletters = newsletterDAO.getNewsletters();

        newsletters.sort(Comparator.comparing(Newsletter::getDate).reversed());

        for (Newsletter newsletter : newsletters) {

            EventScope eventScope = Constants.getNewsletterScopeConfig().getConfig().get(newsletter.getType()).newsletter();

            if (eventScope == EventScope.NONE) {
                continue;
            }

            if (eventScope == EventScope.CONCERNED && newsletter.shouldShowToPlayer(playerData)) {
                if (scope == NewsletterScope.SHOW_ALL) {
                    guis.add(newsletter.createConcernedGuiItem(iconManager, player, playerData, langType, onClick));
                } else if (scope == NewsletterScope.SHOW_ONLY_UNREAD && !newsletter.isRead(player)) {
                    guis.add(newsletter.createGuiItem(iconManager, player, langType, onClick));
                }
            } else if (eventScope == EventScope.ALL
                    && (scope == NewsletterScope.SHOW_ALL
                    || (scope == NewsletterScope.SHOW_ONLY_UNREAD && !newsletter.isRead(player)))) {
                guis.add(newsletter.createGuiItem(iconManager, player, langType, onClick));
            }

        }
        guis.removeAll(Collections.singleton(null));

        return guis;
    }

    public int getNbUnreadNewsletterForPlayer(Player player, ITanPlayer playerData) {
        return getNewsletterForPlayer(player, playerData, NewsletterScope.SHOW_ONLY_UNREAD, null, LangType.ENGLISH).size();
    }

    public void clearOldNewsletters() {
        newsletterDAO.deleteOldNewsletters(Constants.getNbDaysBeforeClearningNewsletter());
    }


    public void markAllAsReadForPlayer(Player player) {
        getNewsletterDAO().markAllAsRead(player);
    }


}
