package org.leralix.tan.events.newsletter.news;

import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.leralix.lib.data.SoundEnum;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.events.newsletter.NewsletterType;
import org.leralix.tan.gui.cosmetic.IconKey;
import org.leralix.tan.gui.cosmetic.IconManager;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.utils.text.DateUtil;
import org.leralix.tan.utils.text.TanChatUtils;
import org.tan.api.interfaces.TanPlayer;
import org.tan.api.interfaces.territory.TanRegion;

import java.util.UUID;
import java.util.function.Consumer;



public class RegionDeletedNews extends Newsletter {

    private final String playerID;
    private final String regionName;

    public RegionDeletedNews(TanRegion regionData, TanPlayer player) {
        super();
        this.playerID = player.getID().toString();
        this.regionName = regionData.getName();
    }

    public RegionDeletedNews(UUID id, long date, String playerID, String oldRegionName) {
        super(id, date);
        this.playerID = playerID;
        this.regionName = oldRegionName;
    }

    public String getPlayerID() {
        return playerID;
    }

    public String getRegionName() {
        return regionName;
    }

    @Override
    public NewsletterType getType() {
        return NewsletterType.REGION_DELETED;
    }

    @Override
    public void broadcast(Player player, ITanPlayer tanPlayer) {
        OfflinePlayer getRegionDeleter = player.getServer().getOfflinePlayer(UUID.fromString(playerID));
        TanChatUtils.message(tanPlayer, Lang.REGION_DELETED_NEWSLETTER.get(getRegionDeleter.getName(), regionName), SoundEnum.GOOD);
    }

    @Override
    public GuiItem createGuiItem(IconManager iconManager, Player player, LangType lang, Consumer<Player> onClick) {
        OfflinePlayer getRegionDeleter = player.getServer().getOfflinePlayer(UUID.fromString(playerID));

        return iconManager.get(IconKey.REGION_BASE_ICON)
                .setName(Lang.REGION_DELETED_NEWSLETTER_TITLE.translate(lang))
                .setDescription(
                        Lang.NEWSLETTER_DATE.get(DateUtil.getRelativeTimeDescription(getDate())),
                        Lang.REGION_DELETED_NEWSLETTER.get(getRegionDeleter.getName(), regionName),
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
}
