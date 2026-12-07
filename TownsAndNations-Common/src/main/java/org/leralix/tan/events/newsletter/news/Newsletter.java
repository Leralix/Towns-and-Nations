package org.leralix.tan.events.newsletter.news;

import org.leralix.tan.TownsAndNations;
import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.events.newsletter.NewsletterType;
import org.leralix.tan.gui.cosmetic.IconManager;
import org.leralix.tan.lang.FilledLang;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.utils.text.DateUtil;

import java.util.UUID;
import java.util.function.Consumer;

public abstract class Newsletter {

    private final UUID id;
    private final long date;

    protected Newsletter(UUID id, long date) {
        this.id = id;
        this.date = date;
    }

    protected Newsletter() {
        this.id = UUID.randomUUID();
        this.date = System.currentTimeMillis();
    }

    public UUID getId() {
        return id;
    }

    public abstract GuiItem createGuiItem(IconManager iconManager, Player player, LangType lang, Consumer<Player> onClick);

    public abstract GuiItem createConcernedGuiItem(IconManager iconManager, Player player, ITanPlayer playerData, LangType lang, Consumer<Player> onClick);

    public abstract boolean shouldShowToPlayer(ITanPlayer player);

    public long getDate() {
        return date;
    }

    public abstract NewsletterType getType();

    public void markAsRead(Player player) {
        markAsRead(player.getUniqueId());
    }

    public void markAsRead(ITanPlayer tanPlayer) {
        markAsRead(tanPlayer.getID());
    }

    public void markAsRead(UUID playerID) {
        TownsAndNations.getPlugin().getNewsletterStorage().getNewsletterDAO().markAsRead(id, playerID);
    }

    public boolean isRead(Player player) {
        return isRead(player.getUniqueId());
    }

    public boolean isRead(UUID playerID) {
        return TownsAndNations.getPlugin().getNewsletterStorage().getNewsletterDAO().hasRead(id, playerID);
    }

    public abstract void broadcast(Player player, ITanPlayer tanPlayer);

    /**
     * Defines if the newsletter should be broadcasted to the player.
     * By default, it calls the broadcast method (everyone is concerned).
     *
     * @param player     The player to check.
     * @param playerData The player data.
     */
    public void broadcastConcerned(Player player, ITanPlayer playerData) {
        broadcast(player, playerData);
    }

    protected GuiItem createBasicNewsletter(
            IconManager iconManager,
            Material material,
            FilledLang title,
            FilledLang fillDescription,
            LangType lang,
            Consumer<Player> onClick,
            Player player
    ) {
        return iconManager.get(material)
                .setName(title.translate(lang))
                .setDescription(
                        Lang.NEWSLETTER_DATE.get(DateUtil.getRelativeTimeDescription(getDate())),
                        fillDescription
                )
                .setClickToAcceptMessage(Lang.NEWSLETTER_RIGHT_CLICK_TO_MARK_AS_READ)
                .setAction(action -> {
                    action.setCancelled(true);
                    if (action.isRightClick()) {
                        markAsRead(player);
                        onClick.accept(player);
                    }
                })
                .asGuiItem(player, lang);
    }
}
