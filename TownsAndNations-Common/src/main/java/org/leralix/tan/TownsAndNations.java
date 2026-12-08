package org.leralix.tan;


import org.leralix.tan.economy.TreasuryService;
import org.leralix.tan.storage.database.transactions.TransactionManager;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.leralix.lib.SphereLib;
import org.leralix.lib.data.PluginVersion;
import org.leralix.lib.utils.config.ConfigUtil;
import org.leralix.tan.api.external.luckperms.LuckpermAPI;
import org.leralix.tan.api.external.papi.PlaceHolderAPI;
import org.leralix.tan.api.external.worldguard.WorldGuardManager;
import org.leralix.tan.api.internal.InternalAPI;
import org.leralix.tan.commands.admin.AdminCommandManager;
import org.leralix.tan.commands.debug.DebugCommandManager;
import org.leralix.tan.commands.player.PlayerCommandManager;
import org.leralix.tan.commands.server.ServerCommandManager;
import org.leralix.tan.data.territory.ChunkClaimValidator;
import org.leralix.tan.events.EventManager;
import org.leralix.tan.events.newsletter.NewsletterEvents;
import org.leralix.tan.events.newsletter.NewsletterStorage;
import org.leralix.tan.gui.cosmetic.IconManager;
import org.leralix.tan.lang.DynamicLang;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.listeners.*;
import org.leralix.tan.listeners.chat.ChatListener;
import org.leralix.tan.listeners.interact.RightClickListener;
import org.leralix.tan.storage.ClaimBlacklistStorage;
import org.leralix.tan.storage.CurrentAttacksStorage;
import org.leralix.tan.storage.LocalChatStorage;
import org.leralix.tan.storage.MinimapManager;
import org.leralix.tan.storage.database.DatabaseHandler;
import org.leralix.tan.storage.database.MySqlHandler;
import org.leralix.tan.storage.database.SQLiteHandler;
import org.leralix.tan.storage.impl.FortDataStorage;
import org.leralix.tan.storage.impl.FortDatabaseStorage;
import org.leralix.tan.storage.stored.*;
import org.leralix.tan.storage.stored.database.*;
import org.leralix.tan.storage.stored.json.*;
import org.leralix.tan.storage.stored.truce.TruceStorage;
import org.leralix.tan.data.timezone.TimeZoneManager;
import org.leralix.tan.storage.stored.json.PremiumStorage;
import org.leralix.tan.war.capture.CaptureManager;
import org.leralix.tan.war.cosmetic.BoundaryRegister;
import org.leralix.tan.storage.invitation.TownInviteDataStorage;
import org.leralix.tan.storage.SudoPlayerStorage;
import org.leralix.tan.storage.PlayerAutoClaimStorage;
import org.leralix.tan.storage.TeleportationRegister;
import org.leralix.tan.tasks.DailyTasks;
import org.leralix.tan.tasks.SaveStats;
import org.leralix.tan.tasks.SecondTask;
import org.leralix.tan.tasks.StartOfServerTask;
import org.leralix.tan.utils.constants.Constants;
import org.leralix.tan.utils.constants.DatabaseConstants;
import org.leralix.tan.utils.economy.EconomyUtil;
import org.leralix.tan.utils.economy.TanEconomyStandalone;
import org.leralix.tan.utils.economy.VaultManager;
import org.leralix.tan.utils.file.FileUtil;
import org.leralix.tan.utils.gameplay.TANCustomNBT;
import org.leralix.tan.utils.graphic.TeamUtils;
import org.leralix.tan.utils.metrics.BstatUtils;
import org.leralix.tan.utils.text.NameFilter;
import org.leralix.tan.utils.text.NumberUtil;
import org.leralix.tan.utils.text.TanChatUtils;
import org.tan.api.TanAPI;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;

/**
 * Main Towns and Nations class, used to load the plugin and to manage the plugin.
 *
 * @author Leralix
 */
public class TownsAndNations extends JavaPlugin {

    public TownsAndNations() {
        super();
    }

    /**
     * Singleton instance of the plugin.
     */
    private static TownsAndNations plugin;
    /**
     * User agent used to access the GitHub API.
     */
    private static final String USER_AGENT = "Mozilla/5.0";
    /**
     * GitHub API link.
     */
    private static final String GITHUB_API_URL = "https://api.github.com/repos/leralix/towns-and-nations/releases/latest";
    /**
     * Current version of the plugin.
     * <p>
     * Used to check if the plugin is up-to-date to the latest version. Also
     * used to check if the plugin has just been updated and config file needs an update
     */
    private static final PluginVersion CURRENT_VERSION = new PluginVersion(1, 0, 6);

    private static final PluginVersion MINIMUM_SUPPORTING_DYNMAP = new PluginVersion(0, 16, 0);

    private static final PluginVersion MINIMUM_SUPPORTING_SPHERELIB = new PluginVersion(0, 6, 1);

    /**
     * The Latest version of the plugin on GitHub.
     * Used to check if the plugin is up to date to the latest version.
     */
    private PluginVersion latestVersion;

    /**
     * This variable is used to check when the plugin has launched
     * If the plugin close in less than 30 seconds, it is most likely a crash
     * during onEnable. Since a crash here might erase stored data, saving will not take place
     */
    private boolean loadedSuccessfully = false;
    /**
     * Database handler used to access the database.
     */
    private DatabaseHandler databaseHandler;

    /**
     * The storage of all playerData
     */
    private PlayerDataStorage playerDataStorage;

    /**
     * Storage of all towns.
     */
    private TownStorage townStorage;

    /**
     * Storage of all regions
     */
    private RegionStorage regionStorage;
    /**
     * Storage of all nations
     */
    private NationStorage nationStorage;
    /**
     * Storage of all landmarks
     */
    private LandmarkStorage landmarkStorage;
    /**
     * Storage of all Wars
     */
    private WarStorage warStorage;
    /**
     * Storage of all forts
     */
    private FortStorage fortStorage;

    /**
     * Storage of all claims
     */
    private ClaimStorage claimStorage;

    private ChunkClaimValidator chunkClaimValidator;

    private TributeStorage tributeStorage;

    private CurrentAttacksStorage currentAttacksStorage;

    private LocalChatStorage localChatStorage;

    private SaveStats saveStats;

    // Former singletons and static storages: their lifetime is now the plugin's (reloads, tests)
    private TimeZoneManager timeZoneManager;

    private PremiumStorage premiumStorage;

    private ClaimBlacklistStorage claimBlacklistStorage;

    private TruceStorage truceStorage;

    private NewsletterStorage newsletterStorage;

    private IconManager iconManager;

    private EventManager eventManager;

    private TransactionManager transactionManager;

    private TreasuryService treasuryService;

    private CaptureManager captureManager;

    private WorldGuardManager worldGuardManager;

    private TeamUtils teamUtils;

    private BoundaryRegister boundaryRegister;

    private TownInviteDataStorage townInviteDataStorage;

    private SudoPlayerStorage sudoPlayerStorage;

    private PlayerAutoClaimStorage playerAutoClaimStorage;

    private TeleportationRegister teleportationRegister;

    private RightClickListener rightClickListener;

    @Override
    public void onEnable() {
        // Plugin startup logic
        plugin = this;
        getLogger().log(Level.INFO, "\u001B[33m----------------Towns & Nations------------------\u001B[0m");
        getLogger().log(Level.INFO, "To report a bug or request a feature, please ask on my discord server: https://discord.gg/Q8gZSFUuzb");

        getLogger().log(Level.INFO, "[TaN] Loading Plugin");

        if (SphereLib.getPluginVersion().isOlderThan(MINIMUM_SUPPORTING_SPHERELIB)) {
            getLogger().log(Level.SEVERE, "[TaN] You need to update SphereLib to use this version of Towns and Nations");
            getLogger().log(Level.SEVERE, "[TaN] Please update SphereLib to version {0} or higher", MINIMUM_SUPPORTING_SPHERELIB);
            getLogger().log(Level.SEVERE, "[TaN] Disabling plugin");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }


        getLogger().log(Level.INFO, "[TaN] -Loading Lang");

        YamlConfiguration langConfig = ConfigUtil.saveAndUpdateResource(this, "lang.yml", Collections.emptyList());
        String lang = langConfig.getString("language", "en");

        File langFolder = new File(TownsAndNations.getPlugin().getDataFolder(), "lang");
        Lang.loadTranslations(langFolder, lang);
        DynamicLang.loadTranslations(langFolder, lang);
        getLogger().info(Lang.LANGUAGE_SUCCESSFULLY_LOADED.getDefault());

        getLogger().log(Level.INFO, "[TaN] -Loading Configs");

        List<String> mainBlackList = List.of(
                "claimBlacklist",
                "wildernessRules",
                "townPermissions",
                "regionPermissions",
                "nationPermissions",
                "propertyPermissions"
        );
        YamlConfiguration mainConfig = ConfigUtil.saveAndUpdateResource(this, "config.yml", mainBlackList);
        YamlConfiguration upgradesConfig = ConfigUtil.saveAndUpdateResource(plugin, "upgrades.yml", List.of("upgrades", "region_upgrades", "nation_upgrades"));

        Constants.init(mainConfig, upgradesConfig);
        NameFilter.reload(mainConfig);
        claimBlacklistStorage = new ClaimBlacklistStorage(mainConfig);
        timeZoneManager = new TimeZoneManager();
        premiumStorage = new PremiumStorage();
        iconManager = new IconManager(this);
        eventManager = new EventManager(getLogger());
        NumberUtil.init();

        getLogger().log(Level.INFO, "[TaN] -Loading Database");
        loadDB();

        getLogger().log(Level.INFO, "[TaN] -Loading Local data");

        if (Constants.isUseRedis()) {
            var config = Constants.getRedisConfig();
            playerDataStorage = new PlayerDatabaseStorage(config);
            townStorage = new TownDatabaseStorage(config);
            regionStorage = new RegionDatabaseStorage(config);
            nationStorage = new NationDatabaseStorage(config);
            landmarkStorage = new LandmarkDatabaseStorage(config);
            warStorage = new WarDatabaseStorage(config, eventManager);
            fortStorage = new FortDatabaseStorage(config);
            claimStorage = new ClaimChunkDatabaseStorage(config);
        } else {
            playerDataStorage = new PlayerJsonStorage();
            townStorage = new TownDataStorage();
            regionStorage = new RegionDataStorage();
            nationStorage = new NationDataStorage();
            landmarkStorage = new LandmarkDataStorage();
            warStorage = new WarDataStorage(eventManager);
            fortStorage = new FortDataStorage();
            claimStorage = new NewClaimedChunkStorage();
        }
        chunkClaimValidator = new org.leralix.tan.data.territory.ChunkClaimValidator(claimStorage, claimBlacklistStorage);
        tributeStorage = new TributeJsonStorage();
        currentAttacksStorage = new CurrentAttacksStorage();
        captureManager = new CaptureManager(playerDataStorage, claimStorage, currentAttacksStorage, fortStorage);

        getLogger().log(Level.INFO, "[TaN] -Loading Economy");
        setupEconomy(playerDataStorage);

        localChatStorage = new LocalChatStorage(playerDataStorage, mainConfig.getBoolean("sendPrivateMessagesToConsole", true));

        townStorage.checkValidWorlds();
        transactionManager = new TransactionManager(databaseHandler.getDataSource(), getLogger());
        treasuryService = new TreasuryService(transactionManager, playerDataStorage);
        newsletterStorage = new NewsletterStorage(databaseHandler.getDataSource(), playerDataStorage, timeZoneManager, iconManager);
        newsletterStorage.clearOldNewsletters();
        eventManager.registerEvents(new NewsletterEvents(newsletterStorage));
        truceStorage = new TruceStorage();
        FileUtil.setEnable(mainConfig.getBoolean("archiveHistory", false));
        EconomyUtil.init(playerDataStorage);
        TanChatUtils.init(playerDataStorage);
        teamUtils = new TeamUtils(this, playerDataStorage);
        MinimapManager minimapManager = new MinimapManager(playerDataStorage);

        boundaryRegister = new BoundaryRegister();
        townInviteDataStorage = new TownInviteDataStorage();
        sudoPlayerStorage = new SudoPlayerStorage();
        playerAutoClaimStorage = new PlayerAutoClaimStorage();
        teleportationRegister = new TeleportationRegister(this, claimStorage);
        rightClickListener = new RightClickListener(playerDataStorage);
        worldGuardManager = new WorldGuardManager();

        this.saveStats = new SaveStats(this);

        getLogger().log(Level.INFO, "[TaN] -Loading blocks data");
        TANCustomNBT.setBlocsData(townStorage, fortStorage);


        getLogger().log(Level.INFO, "[TaN] -Registering Dependencies");

        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            getLogger().log(Level.INFO, "[TaN] -Registering PlaceholderAPI");
            new PlaceHolderAPI(
                    playerDataStorage,
                    townStorage,
                    regionStorage,
                    nationStorage,
                    localChatStorage
            ).register();
        }

        if (Bukkit.getPluginManager().isPluginEnabled("WorldGuard")) {
            getLogger().log(Level.INFO, "[TaN] -Registering WorldGuard");
            worldGuardManager.register();
        }

        if (Bukkit.getPluginManager().isPluginEnabled("LuckPerms")) {
            getLogger().log(Level.INFO, "[TaN] -Registering LuckPerms");
            var luckpermAPI = new LuckpermAPI();
            luckpermAPI.createContexts(
                    playerDataStorage,
                    townStorage,
                    regionStorage,
                    nationStorage,
                    TownsAndNations.getPlugin().getClaimStorage()
            );
        }

        checkForUpdate();

        getLogger().log(Level.INFO, "[TaN] -Registering API");

        TanAPI.register(new InternalAPI(CURRENT_VERSION, this));

        BstatUtils.initBStats(this, getLogger(), townStorage, regionStorage, nationStorage);

        getLogger().log(Level.INFO, "[TaN] -Registering Tasks");
        saveStats.startSchedule();

        DailyTasks dailyTasks = new DailyTasks(playerDataStorage, Constants.getDailyTaskHour(), Constants.getDailyTaskMinute(), newsletterStorage, transactionManager);
        dailyTasks.scheduleMidnightTask();
        SecondTask secondTask = new SecondTask(playerDataStorage, minimapManager, captureManager, boundaryRegister);
        secondTask.startScheduler();
        StartOfServerTask.registerTasks(fortStorage, claimStorage, warStorage);

        getLogger().log(Level.INFO, "[TaN] -Loading commands");
        enableEventList(minimapManager);
        getCommand("tan").setExecutor(new PlayerCommandManager(
                playerDataStorage,
                townStorage,
                regionStorage,
                nationStorage,
                fortStorage,
                claimStorage,
                localChatStorage,
                minimapManager,
                boundaryRegister,
                playerAutoClaimStorage,
                townInviteDataStorage,
                teleportationRegister,
                treasuryService)
        );
        getCommand("tanadmin").setExecutor(new AdminCommandManager(playerDataStorage, sudoPlayerStorage, claimBlacklistStorage, iconManager, treasuryService));
        getCommand("tandebug").setExecutor(new DebugCommandManager(saveStats, dailyTasks));
        getCommand("tanserver").setExecutor(new ServerCommandManager(playerDataStorage, townStorage, landmarkStorage));

        loadedSuccessfully = true;
        getLogger().log(Level.INFO, "[TaN] Plugin loaded successfully");
        getLogger().info("\u001B[33m----------------Towns & Nations------------------\u001B[0m");
    }

    private void loadDB() {

        DatabaseConstants constants = Constants.databaseConstants();

        String dbName = constants.getDbType();
        if (dbName != null && dbName.equalsIgnoreCase("sqlite")) {
            String dbPath = getDataFolder().getAbsolutePath() + "/database/main.db";
            databaseHandler = new SQLiteHandler(dbPath);
        }
        if (dbName != null && dbName.equalsIgnoreCase("mysql")) {
            databaseHandler = new MySqlHandler(
                    constants.getHost(),
                    constants.getPort(),
                    constants.getName(),
                    constants.getUser(),
                    constants.getPassword());
        }

        if (databaseHandler == null) {
            getLogger().log(Level.SEVERE, "[TaN] Invalid database type: " + dbName + ". Disabling plugin.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }
        try {
            databaseHandler.connect();
        } catch (SQLException e) {
            getLogger().log(Level.SEVERE, "[TaN] Error while connecting to the database");
            Bukkit.getPluginManager().disablePlugin(this);
        }
    }

    /**
     * Method used to set up the economy of the server if Vault is enabled.
     */
    private void setupEconomy(PlayerDataStorage playerDataStorage) {
        if (getServer().getPluginManager().getPlugin("Vault") == null) {
            getLogger().log(Level.INFO, "[TaN] -Vault is not detected. Running standalone economy");
            EconomyUtil.register(new TanEconomyStandalone());
        } else {
            VaultManager.setupVault(getLogger(), playerDataStorage);
        }
    }

    /**
     * Disable the plugin
     * If the plugin has been closed less than 30 seconds after launch, the data will not be saved.
     */
    @Override
    public void onDisable() {
        if (!loadedSuccessfully) {
            getLogger().info("[TaN] Not saving data because plugin crashed during loading");
            getLogger().info("[TaN] Plugin disabled");
            return;
        }

        getLogger().info("[TaN] Savings Data");

        saveStats.saveAll();
        if (transactionManager != null) {
            transactionManager.close();
        }

        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        getLogger().info("[TaN] Plugin disabled");
        getLogger().info("[00:23:37 INFO]: ----------------Towns & Nations------------------\n");
    }

    /**
     * Enable every event listener of the plugin.
     */
    private void enableEventList(MinimapManager minimapManager) {
        PluginManager pluginManager = getServer().getPluginManager();
        pluginManager.registerEvents(new ChatListener(playerDataStorage, rightClickListener), this);
        pluginManager.registerEvents(new ChunkListener(playerDataStorage, claimStorage, sudoPlayerStorage), this);
        pluginManager.registerEvents(new PlayerJoinListener(playerDataStorage, currentAttacksStorage, minimapManager, premiumStorage, newsletterStorage, teamUtils), this);
        pluginManager.registerEvents(new PlayerEnterChunkListener(playerDataStorage, claimStorage, minimapManager, playerAutoClaimStorage), this);
        pluginManager.registerEvents(new ChatScopeListener(localChatStorage), this);
        pluginManager.registerEvents(new MobSpawnListener(claimStorage), this);
        pluginManager.registerEvents(new SpawnListener(playerDataStorage, teleportationRegister), this);
        pluginManager.registerEvents(new PropertySignListener(playerDataStorage, townStorage, claimStorage), this);
        pluginManager.registerEvents(new FortBannerListener(playerDataStorage, fortStorage), this);
        pluginManager.registerEvents(new LandmarkChestListener(playerDataStorage), this);
        pluginManager.registerEvents(new EconomyInitialiser(), this);
        pluginManager.registerEvents(new CommandBlocker(playerDataStorage, currentAttacksStorage), this);
        pluginManager.registerEvents(new AttackListener(playerDataStorage), this);
        pluginManager.registerEvents(rightClickListener, this);
    }

    /**
     * Get the plugin instance
     *
     * @return the plugin instance
     */
    public static TownsAndNations getPlugin() {
        return plugin;
    }

    /**
     * Check GitHub and notify admins if a new version of Towns and Nations is available.
     * This method is called when the plugin is enabled.
     */
    private void checkForUpdate() {
        // In case of any error, we consider the plugin is up to date
        latestVersion = CURRENT_VERSION;
        if (!TownsAndNations.getPlugin().getConfig().getBoolean("CheckForUpdate", true)) {
            getLogger().info("[TaN] Update check is disabled");
            return;
        }
        try {
            URL url = new URL(GITHUB_API_URL);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setRequestProperty("User-Agent", USER_AGENT);
            con.setConnectTimeout(2000);
            con.setReadTimeout(2000);

            int responseCode = con.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                StringBuilder response = new StringBuilder();
                try (BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
                    String inputLine;
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                }

                latestVersion = extractVersionFromResponse(response.toString());
                if (CURRENT_VERSION.isOlderThan(latestVersion)) {
                    getLogger().log(Level.INFO, "[TaN] A new version is available : {0}", latestVersion);
                } else {
                    getLogger().info("[TaN] Towns and Nation is up to date: " + CURRENT_VERSION);
                }
            } else {
                getLogger().info("[TaN] An error occurred while trying to accesses github API.");
                getLogger().info("[TaN] GitHub API response code: " + responseCode);
            }
        } catch (Exception e) {
            getLogger().log(Level.WARNING, "[TaN] An error occurred while trying to check for updates.", e);
        }
    }

    /**
     * Extract the version of the plugin from the response of the GitHub API.
     *
     * @param response the json of the GitHub API
     * @return the {@link PluginVersion Version} of the plugin.
     */
    private PluginVersion extractVersionFromResponse(String response) {
        JsonObject jsonResponse = JsonParser.parseString(response).getAsJsonObject();
        String version = jsonResponse.get("tag_name").getAsString();
        return new PluginVersion(version);
    }

    /**
     * Check if the plugin is up-to-date to the latest version outside the main class
     *
     * @return true if the plugin is up-to-date, false otherwise.
     */
    public boolean isLatestVersion() {
        return !CURRENT_VERSION.isOlderThan(latestVersion);
    }

    /**
     * Get the latest version of the plugin from GitHub
     *
     * @return the latest version of the plugin
     */
    public PluginVersion getLatestVersion() {
        return latestVersion;
    }

    /**
     * Get the current version of the plugin
     *
     * @return the current version of the plugin
     */
    public PluginVersion getCurrentVersion() {
        return CURRENT_VERSION;
    }

    public PluginVersion getMinimumSupportingDynmap() {
        return MINIMUM_SUPPORTING_DYNMAP;
    }

    public DatabaseHandler getDatabaseHandler() {
        return databaseHandler;
    }

    public PlayerDataStorage getPlayerDataStorage() {
        return playerDataStorage;
    }

    public TownStorage getTownStorage() {
        return townStorage;
    }

    public RegionStorage getRegionStorage() {
        return regionStorage;
    }

    public NationStorage getNationStorage() {
        return nationStorage;
    }

    public LandmarkStorage getLandmarkStorage() {
        return landmarkStorage;
    }

    public WarStorage getWarStorage() {
        return warStorage;
    }

    public FortStorage getFortStorage() {
        return fortStorage;
    }

    public ClaimStorage getClaimStorage() {
        return claimStorage;
    }

    public ChunkClaimValidator getChunkClaimValidator() {
        return chunkClaimValidator;
    }

    public TributeStorage getTributeStorage() {
        return tributeStorage;
    }

    public CurrentAttacksStorage getCurrentAttackStorage() {
        return currentAttacksStorage;
    }

    // Accessors below are only for menus and data objects, which do not get constructor injection yet.
    // Commands, listeners and tasks receive these objects through their constructor.

    public TimeZoneManager getTimeZoneManager() {
        return timeZoneManager;
    }

    public PremiumStorage getPremiumStorage() {
        return premiumStorage;
    }

    public ClaimBlacklistStorage getClaimBlacklistStorage() {
        return claimBlacklistStorage;
    }

    public TruceStorage getTruceStorage() {
        return truceStorage;
    }

    public TreasuryService getTreasuryService() {
        return treasuryService;
    }

    public TransactionManager getTransactionManager() {
        return transactionManager;
    }

    public EventManager getEventManager() {
        return eventManager;
    }

    public IconManager getIconManager() {
        return iconManager;
    }

    public NewsletterStorage getNewsletterStorage() {
        return newsletterStorage;
    }

    public CaptureManager getCaptureManager() {
        return captureManager;
    }

    public WorldGuardManager getWorldGuardManager() {
        return worldGuardManager;
    }

    public TeamUtils getTeamUtils() {
        return teamUtils;
    }

    public SudoPlayerStorage getSudoPlayerStorage() {
        return sudoPlayerStorage;
    }

    public TownInviteDataStorage getTownInviteDataStorage() {
        return townInviteDataStorage;
    }

    public TeleportationRegister getTeleportationRegister() {
        return teleportationRegister;
    }

    public RightClickListener getRightClickListener() {
        return rightClickListener;
    }
}

