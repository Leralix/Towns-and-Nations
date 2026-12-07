package org.leralix.tan.events.newsletter.news;

import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.leralix.lib.data.SoundEnum;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.events.newsletter.NewsletterType;
import org.leralix.tan.gui.cosmetic.IconManager;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.utils.gameplay.TerritoryUtil;
import org.leralix.tan.utils.text.DateUtil;
import org.leralix.tan.utils.text.TanChatUtils;
import org.tan.api.interfaces.territory.TanTerritory;

import java.util.UUID;
import java.util.function.Consumer;



public class TerritoryIndependentNews extends Newsletter {

    private final String formerMasterID;
    private final String independentTerritoryID;

    public TerritoryIndependentNews(TanTerritory independentTerritoryID, TanTerritory formerMasterID) {
        super();
        this.independentTerritoryID = independentTerritoryID.getID();
        this.formerMasterID = formerMasterID.getID();
    }

    public TerritoryIndependentNews(UUID id, long date, String independentTerritoryID, String formerMasterID) {
        super(id, date);
        this.independentTerritoryID = independentTerritoryID;
        this.formerMasterID = formerMasterID;
    }

    public String getFormerMasterID() {
        return formerMasterID;
    }

    public String getIndependentTerritoryID() {
        return independentTerritoryID;
    }

    @Override
    public GuiItem createGuiItem(IconManager iconManager, Player player, LangType lang, Consumer<Player> onClick) {
        Territory leavingTown = TerritoryUtil.getTerritory(formerMasterID);
        Territory region = TerritoryUtil.getTerritory(independentTerritoryID);
        if (leavingTown == null || region == null)
            return null;

        return iconManager.get(Material.GOLDEN_HELMET)
                .setName(Lang.TOWN_LEAVE_REGION_NEWSLETTER_TITLE.translate(lang))
                .setDescription(
                        Lang.NEWSLETTER_DATE.get(DateUtil.getRelativeTimeDescription(getDate())),
                        Lang.TOWN_LEAVE_REGION_NEWSLETTER.get(leavingTown.getColoredName(), region.getColoredName())
                )
                .setClickToAcceptMessage(Lang.NEWSLETTER_RIGHT_CLICK_TO_MARK_AS_READ)
                .setAction(action -> {
                            action.setCancelled(true);
                            if (action.isRightClick()) {
                                markAsRead(player);
                                onClick.accept(player);
                            }
                        }
                )
                .asGuiItem(player, lang);
    }

    @Override
    public GuiItem createConcernedGuiItem(IconManager iconManager, Player player, ITanPlayer playerData, LangType lang, Consumer<Player> onClick) {
        return createGuiItem(iconManager, player, lang, onClick);
    }

    @Override
    public boolean shouldShowToPlayer(ITanPlayer player) {
        Territory leavingTown = TerritoryUtil.getTerritory(formerMasterID);
        if (leavingTown == null)
            return false;
        Territory region = TerritoryUtil.getTerritory(independentTerritoryID);
        if (region == null)
            return false;
        return leavingTown.isPlayerIn(player) || region.isPlayerIn(player);
    }

    @Override
    public NewsletterType getType() {
        return NewsletterType.TERRITORY_VASSAL_INDEPENDENT;
    }

    @Override
    public void broadcast(Player player, ITanPlayer tanPlayer) {
        Territory leavingTown = TerritoryUtil.getTerritory(formerMasterID);
        if (leavingTown == null)
            return;
        Territory region = TerritoryUtil.getTerritory(independentTerritoryID);
        if (region == null)
            return;

        TanChatUtils.message(tanPlayer, Lang.TOWN_LEAVE_REGION_NEWSLETTER.get(leavingTown.getColoredName(), region.getColoredName()), SoundEnum.MINOR_GOOD);
    }
}
