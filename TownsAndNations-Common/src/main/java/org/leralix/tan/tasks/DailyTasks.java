package org.leralix.tan.tasks;


import org.bukkit.scheduler.BukkitRunnable;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.building.property.PropertyData;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.data.territory.Town;
import org.leralix.tan.events.newsletter.NewsletterStorage;
import org.leralix.tan.gui.scope.BrowseScope;
import org.leralix.tan.storage.database.transactions.TransactionManager;
import org.leralix.tan.storage.stored.PlayerDataStorage;
import org.leralix.tan.utils.constants.Constants;
import org.leralix.tan.utils.file.ArchiveUtil;
import org.leralix.tan.utils.gameplay.TerritoryUtil;

import java.util.Calendar;
import java.util.GregorianCalendar;

public class DailyTasks {

    private final PlayerDataStorage playerDataStorage;
    private final int hourTime;
    private final int minuteTime;

    private final NewsletterStorage newsletterStorage;

    private final TransactionManager transactionManager;

    public DailyTasks(PlayerDataStorage playerDataStorage, int hourTime, int minuteTime, NewsletterStorage newsletterStorage, TransactionManager transactionManager) {
        this.transactionManager = transactionManager;
        this.newsletterStorage = newsletterStorage;
        this.playerDataStorage = playerDataStorage;
        this.hourTime = hourTime;
        this.minuteTime = minuteTime;
    }

    public void scheduleMidnightTask() {
        new BukkitRunnable() {
            @Override
            public void run() {

                Calendar calendar = new GregorianCalendar();

                if (calendar.get(Calendar.HOUR_OF_DAY) == hourTime && calendar.get(Calendar.MINUTE) == minuteTime) {
                    executeMidnightTasks();
                }
            }
        }.runTaskTimer(TownsAndNations.getPlugin(), 0L, 1200L); // Execute every 1200 ticks (1 minute)
    }

    public void executeMidnightTasks() {
        propertyRent();


        for(Territory territory : TerritoryUtil.getTerritories(BrowseScope.ALL)){
            territory.executeTasks();
        }

        clearOldTransaction();
        updatePlayerUsernames();

        newsletterStorage.clearOldNewsletters();
        TownsAndNations.getPlugin().getLandmarkStorage().generateAllResources();
        ArchiveUtil.archiveFiles();
    }

    private void updatePlayerUsernames() {
        for(ITanPlayer player : playerDataStorage.getAllPlayers()){
            player.clearName();
        }
    }

    private void propertyRent() {
        for (Town town : TownsAndNations.getPlugin().getTownStorage().getAll().values()) {
            for (PropertyData property : town.getPropertiesInternal()) {
                if (property.isRented()) {
                    property.payRent();
                }
            }
        }
    }


    private void clearOldTransaction() {
        transactionManager.deleteOldTransactions(Constants.getNbDaysBeforeClearningTransactions());
    }
}
