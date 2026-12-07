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

public class WarEndedNewsletter extends Newsletter {

    private final String winningTerritoryID;
    private final String defeatedTerritoryID;
    private final int nbAppliedWargoals;

    public WarEndedNewsletter(TanTerritory winner, TanTerritory defeated, int nbAppliedWargoals) {
        this.winningTerritoryID = winner.getID();
        this.defeatedTerritoryID = defeated.getID();
        this.nbAppliedWargoals = nbAppliedWargoals;
    }

    public WarEndedNewsletter(UUID id, long date, String winningTerritoryID, String defeatedTerritoryID, int nbAppliedWargoals) {
        super(id, date);
        this.winningTerritoryID = winningTerritoryID;
        this.defeatedTerritoryID = defeatedTerritoryID;
        this.nbAppliedWargoals = nbAppliedWargoals;
    }

    public String getWinningTerritoryID() {
        return winningTerritoryID;
    }

    public String getDefeatedTerritoryID() {
        return defeatedTerritoryID;
    }

    public int getNbAppliedWargoals() {
        return nbAppliedWargoals;
    }

    @Override
    public GuiItem createGuiItem(IconManager iconManager, Player player, LangType lang, Consumer<Player> onClick) {
        Territory winningTerritory = TerritoryUtil.getTerritory(winningTerritoryID);
        Territory defeatedTerritory = TerritoryUtil.getTerritory(defeatedTerritoryID);
        if (winningTerritory == null || defeatedTerritory == null)
            return null;

        return iconManager.get(Material.SHIELD)
                .setName(Lang.WAR_ENDED_TITLE.translate(lang))
                .setDescription(
                        Lang.NEWSLETTER_DATE.get(DateUtil.getRelativeTimeDescription(getDate())),
                        Lang.WAR_ENDED.get(
                                winningTerritory.getColoredName(),
                                defeatedTerritory.getColoredName(),
                                Integer.toString(nbAppliedWargoals)
                        )
                )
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
        return true;
    }

    @Override
    public NewsletterType getType() {
        return NewsletterType.WAR_ENDED;
    }

    @Override
    public void broadcast(Player player, ITanPlayer tanPlayer) {
        Territory winningTerritory = TerritoryUtil.getTerritory(winningTerritoryID);
        Territory defeatedTerritory = TerritoryUtil.getTerritory(defeatedTerritoryID);
        if (winningTerritory == null || defeatedTerritory == null)
            return;

        TanChatUtils.message(tanPlayer,
                Lang.WAR_ENDED.get(
                        winningTerritory.getColoredName(),
                        defeatedTerritory.getColoredName(),
                        Integer.toString(nbAppliedWargoals)
                ), SoundEnum.MINOR_LEVEL_UP);
    }
}
