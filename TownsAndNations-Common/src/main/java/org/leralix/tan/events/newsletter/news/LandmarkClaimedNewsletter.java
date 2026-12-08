package org.leralix.tan.events.newsletter.news;

import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.building.landmark.Landmark;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.events.newsletter.NewsletterType;
import org.leralix.tan.gui.cosmetic.IconManager;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.utils.gameplay.TerritoryUtil;
import org.leralix.tan.utils.text.DateUtil;
import org.leralix.tan.utils.text.TanChatUtils;
import org.tan.api.interfaces.buildings.TanLandmark;
import org.tan.api.interfaces.territory.TanTerritory;

import java.util.UUID;
import java.util.function.Consumer;

public class LandmarkClaimedNewsletter extends Newsletter {

    private final String landmarkID;
    private final String newOwnerID;

    public LandmarkClaimedNewsletter(UUID id, long date, String landmarkID, String newOwnerID) {
        super(id, date);
        this.landmarkID = landmarkID;
        this.newOwnerID = newOwnerID;
    }

    public LandmarkClaimedNewsletter(TanLandmark landmark, TanTerritory newOwner) {
        this.landmarkID = landmark.getID();
        this.newOwnerID = newOwner.getID();
    }

    public String getLandmarkID() {
        return landmarkID;
    }

    public String getNewOwnerID() {
        return newOwnerID;
    }

    @Override
    public GuiItem createGuiItem(IconManager iconManager, Player player, LangType langType, Consumer<Player> onClick) {
        Territory newOwner = TerritoryUtil.getTerritory(newOwnerID);
        Landmark landmark = TownsAndNations.getPlugin().getLandmarkStorage().get(landmarkID);

        if (landmark == null || newOwner == null) {
            return null;
        }

        return iconManager.get(Material.CHEST)
                .setName(Lang.LANDMARK_CLAIMED_NEWSLETTER_TITLE.translate(langType))
                .setDescription(
                        Lang.NEWSLETTER_DATE.get(DateUtil.getRelativeTimeDescription(getDate())),
                        Lang.LANDMARK_CLAIMED_NEWSLETTER.get(newOwner.getColoredName(), landmark.getName())
                )
                .setAction(event -> {
                    event.setCancelled(true);
                    if (event.isRightClick()) {
                        markAsRead(player);
                        onClick.accept(player);
                    }
                })
                .asGuiItem(player, langType);
    }

    @Override
    public GuiItem createConcernedGuiItem(IconManager iconManager, Player player, ITanPlayer playerData, LangType lang, Consumer<Player> onClick) {
        return createGuiItem(iconManager, player, lang, onClick);
    }

    @Override
    public boolean shouldShowToPlayer(ITanPlayer player) {
        Territory territoryData = TerritoryUtil.getTerritory(newOwnerID);
        if (territoryData == null) return false;
        return territoryData.isPlayerIn(player);
    }

    @Override
    public NewsletterType getType() {
        return NewsletterType.LANDMARK_CLAIMED;
    }

    @Override
    public void broadcast(Player player, ITanPlayer tanPlayer) {
        Territory newOwner = TerritoryUtil.getTerritory(newOwnerID);
        Landmark landmark = TownsAndNations.getPlugin().getLandmarkStorage().get(landmarkID);
        if(newOwner != null){
            TanChatUtils.message(tanPlayer, Lang.LANDMARK_CLAIMED_NEWSLETTER.get(newOwner.getColoredName(), landmark.getName()));
        }
    }
}
