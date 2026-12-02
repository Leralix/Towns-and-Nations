package org.leralix.tan.utils.metrics;

import org.bstats.bukkit.Metrics;
import org.bstats.charts.SimplePie;
import org.bstats.charts.SingleLineChart;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.storage.stored.NationStorage;
import org.leralix.tan.storage.stored.RegionStorage;
import org.leralix.tan.storage.stored.TownStorage;
import org.leralix.tan.utils.economy.EconomyUtil;

import java.util.logging.Level;
import java.util.logging.Logger;

public class BstatUtils {

    /**
     * Initialise BStat if outside a test environment
     */
    public static void initBStats(
            TownsAndNations plugin,
            Logger logger,
            TownStorage townStorage,
            RegionStorage regionStorage,
            NationStorage nationStorage
    ) {
        if (!Metrics.class.getPackageName().startsWith("org.leralix.tan")) {
            return;
        }
        Metrics metrics;
        try {
            metrics = new Metrics(plugin, 20527);
        } catch (IllegalStateException e) {
            logger.log(Level.WARNING, "[TaN] Failed to submit stats to bStats : " + e.getMessage());
            return;
        }

        metrics.addCustomChart(new SimplePie("used_language", () -> Lang.getServerLang().getCode()));
        metrics.addCustomChart(new SimplePie("used_economy", EconomyUtil::getEconomyPluginName));

        metrics.addCustomChart(new SingleLineChart("number_of_town", townStorage::getNumber));
        metrics.addCustomChart(new SingleLineChart("number_of_region", regionStorage::getNumber));
        metrics.addCustomChart(new SingleLineChart("number_of_nation", nationStorage::getNumber));
    }
}
