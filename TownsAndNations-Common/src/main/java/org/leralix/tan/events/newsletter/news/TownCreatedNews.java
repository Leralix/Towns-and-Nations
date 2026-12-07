package org.leralix.tan.events.newsletter.news;

import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.leralix.lib.data.SoundEnum;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Town;
import org.leralix.tan.events.newsletter.NewsletterType;
import org.leralix.tan.gui.cosmetic.IconKey;
import org.leralix.tan.gui.cosmetic.IconManager;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.utils.text.DateUtil;
import org.leralix.tan.utils.text.TanChatUtils;
import org.tan.api.interfaces.TanPlayer;
import org.tan.api.interfaces.territory.TanTown;

import java.util.UUID;
import java.util.function.Consumer;


public class TownCreatedNews extends Newsletter {

    private final String playerID;
    private final String townID;

    public TownCreatedNews(TanTown townData, TanPlayer player) {
        this(townData.getID(), player.getID().toString());
    }

    public TownCreatedNews(String townID, String playerID) {
        super();
        this.townID = townID;
        this.playerID = playerID;
    }

    public TownCreatedNews(UUID id, long date, String playerID, String townID) {
        super(id, date);
        this.playerID = playerID;
        this.townID = townID;
    }

    public String getPlayerID() {
        return playerID;
    }

    public String getTownID() {
        return townID;
    }

    @Override
    public GuiItem createGuiItem(IconManager iconManager, Player player, LangType lang, Consumer<Player> onClick) {
        OfflinePlayer townCreator = Bukkit.getOfflinePlayer(UUID.fromString(playerID));

        Town townData = TownsAndNations.getPlugin().getTownStorage().get(townID);
        if (townData == null)
            return null;

        return iconManager.get(IconKey.TOWN_BASE_ICON)
                .setName(Lang.TOWN_CREATED_NEWSLETTER_TITLE.translate(lang))
                .setDescription(
                        Lang.NEWSLETTER_DATE.get(DateUtil.getRelativeTimeDescription(getDate())),
                        Lang.TOWN_CREATED_NEWSLETTER.get(townCreator.getName(), townData.getColoredName()),
                        Lang.NEWSLETTER_RIGHT_CLICK_TO_MARK_AS_READ.get()
                )
                .setAction(action -> {
                    action.setCancelled(true);
                    if (action.isRightClick()) {
                        markAsRead(player);
                        onClick.accept(player);
                    }
                })
                .asGuiItem(player, lang);
    }

    @Override
    public GuiItem createConcernedGuiItem(IconManager iconManager, Player player, ITanPlayer playerData, LangType lang, Consumer<Player> onClick) {
        return createGuiItem(iconManager, player, lang, onClick);
    }

    @Override
    public boolean shouldShowToPlayer(ITanPlayer player) {
        return true;
    }

    @Override
    public NewsletterType getType() {
        return NewsletterType.TOWN_CREATED;
    }

    @Override
    public void broadcast(Player player, ITanPlayer tanPlayer) {
        OfflinePlayer townCreator = Bukkit.getOfflinePlayer(UUID.fromString(playerID));

        Town townData = TownsAndNations.getPlugin().getTownStorage().get(townID);
        if (townData == null)
            return;
        TanChatUtils.message(tanPlayer, Lang.TOWN_CREATED_NEWSLETTER.get(townCreator.getName(), townData.getColoredName()), SoundEnum.GOOD);
    }
}
