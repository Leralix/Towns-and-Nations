package org.leralix.tan.utils.constants;

import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.leralix.tan.data.chunk.ChunkType;
import org.leralix.tan.data.territory.*;
import org.leralix.tan.data.territory.permission.GeneralChunkSetting;
import org.leralix.tan.data.territory.relation.TownRelation;
import org.leralix.tan.data.upgrade.NewUpgradeStorage;
import org.leralix.tan.storage.MobChunkSpawnStorage;
import org.leralix.tan.utils.Range;
import org.leralix.tan.utils.constants.database.RedisConfig;
import org.leralix.tan.utils.constants.enums.ChunkCapExtendedStrategy;
import org.leralix.tan.war.WarTimeSlot;
import org.tan.api.interfaces.territory.TanTerritory;

import java.util.*;

public class Constants {

    private Constants() {
        throw new AssertionError("Static class");
    }

    //Config
    private static boolean onlineMode;
    private static DatabaseConstants databaseConstants;
    private static int dailyTaskHour;
    private static int dailyTaskMinute;
    private static int nbDaysBeforeClearningTransactions;
    private static int nbDaysBeforeClearningNewsletter;
    private static NewsletterScopeConfig newsletterScopeConfig;
    private static String falsePlaceholderString;
    private static String truePlaceholderString;
    //Economy
    private static boolean useStandaloneEconomy;
    private static double startingBalance;
    private static double maxPayRange;
    private static int nbDigits;
    //Cosmetic
    /**
     * If Enabled, player username will have a prefix of their town name.
     * This option cannot be enabled with allowColorCodes.
     */
    private static boolean allowTownTag;
    private static Range prefixSize;
    private static String townTagFormat;
    private static boolean allowColorCode;
    private static String baseCurrencyChar;
    private static boolean showCurrency;
    private static BoundaryParticle boundaryParticles;

    //Territory
    private static int townCost;
    private static int townMaxNameSize;
    private static int townMaxDescriptionSize;
    private static int regionCost;
    private static int regionMaxNameSize;
    private static int regionMaxDescriptionSize;
    private static int nationCost;
    private static int nationMaxNameSize;
    private static int nationMaxDescriptionSize;
    private static int maxRankSize;
    private static int rankNameSize;
    private static boolean displayTerritoryColor;
    private static int territoryClaimBufferZone;
    private static int minimumNumberOfChunksUnclaimed;
    private static double percentageOfChunksUnclaimed;
    private static boolean preventOrphanChunks;
    private static TownRelation relationAfterSurrender;
    private static MobChunkSpawnStorage mobChunkSpawnStorage;

    private static boolean enableNation;
    private static boolean enableRegion;
    private static int changeTownNameCost;
    private static int changeNationNameCost;
    private static int changeRegionNameCost;
    private static boolean worldGuardOverrideWilderness;
    private static boolean worldGuardOverrideTown;
    private static boolean worldGuardOverrideRegion;
    private static boolean worldGuardOverrideNation;
    private static boolean worldGuardOverrideLandmark;

    //Buildings
    private static double fortCost;
    private static double fortProtectionRadius;
    private static int fortMaxNameSize;
    private static double fortCaptureRadius;
    private static boolean useAsOutpost;
    private static int fortCaptureTime;
    private static boolean claimAllIfCaptured;

    //Properties
    private static int maxPropertyNameSize;
    private static int maxPropertyDescriptionSize;
    private static int maxPropertySignMargin;
    private static int maxPropertySize;
    private static Particle propertyBoundaryParticles;
    private static boolean enablePropertySignProtection;
    private static boolean payRentAtStart;

    //Wars
    private static boolean simpleWarMode;
    private static int warDeclareCost;
    private static boolean warRequiresUpgrade;
    private static boolean enableLeavingWars;
    private static WarTimeSlot warTimeSlot;
    private static double warBoundaryRadius;
    private static boolean notifyWhenEnemyEnterTerritory;
    private static boolean setCapitalAtCreation;

    private static Map<TownRelation, RelationConstant> relationsConstants;
    private static Set<String> allRelationBlacklistedCommands;
    private static boolean adminApprovalForStartOfAttack;
    private static int capturePercentageToSurrender;
    private static int captureCapitalBonusPercentage;
    private static PermissionAtWars permissionAtWars;

    private static int attackDuration;
    private static int minTimeBeforeAttack;
    private static int maxTimeBeforeAttack;
    private static int chunkCaptureTime;
    private static List<String> blacklistedCommandsDuringAttacks;
    private static List<String> onceStartCommands;
    private static List<String> onceEndCommands;
    private static List<String> perPlayerStartCommands;
    private static List<String> perPlayerEndCommands;

    private static int nbChunkToCaptureMax;
    private static int tributeDuration;
    private static double maxTributeAmount;

    //Claims
    private static boolean noCheckIfEventCancelled;
    private static ChunkPermissionConfig chunkPermissionConfig;
    private static GeneralChunkSettings generalChunkSettings;
    private static WildernessRules wildernessRules;

    private static DoublePermissionCheck doublePermissionCheck;
    private static boolean allowNonAdjacentChunksForTown;
    private static boolean allowNonAdjacentChunksForRegion;
    private static boolean allowNonAdjacentChunksForNation;
    private static double claimLandmarkCost;
    private static boolean landmarkClaimRequiresEncirclement;

    private static int claimAreaChunkLimit;

    private static int landmarkStorageCapacity;
    private static int landmarkMaxNameSize;

    private static ChunkCapExtendedStrategy chunkCapExceededStrategy;

    //Teleportation
    private static int timeBeforeTeleport;
    private static boolean cancelTeleportOnMoveHead;
    private static boolean cancelTeleportOnMovePosition;
    private static boolean cancelTeleportOnDamage;
    private static boolean allowShareOfTeleportation;
    private static boolean allowFortTeleport;
    private static boolean allowFortTeleportDuringWar;

    //Storage
    private static boolean useRedis;
    private static RedisConfig redisConfig;

    //Upgrades
    private static NewUpgradeStorage upgradeStorage;
    private static int townMaxLevel;
    private static int regionMaxLevel;
    private static int nationMaxLevel;
    private static UpgradeExpression upgradeExpression;

    public static void init(FileConfiguration config, FileConfiguration upgradeConfig) {


        onlineMode = config.getBoolean("onlineMode", true);
        databaseConstants = new DatabaseConstants(config.getConfigurationSection("database"));
        dailyTaskHour = config.getInt("taxHourTime", 0);
        dailyTaskMinute = config.getInt("taxMinuteTime", 0);
        nbDaysBeforeClearningTransactions = config.getInt("nbDaysBeforeTransactionDeletion", 90);
        nbDaysBeforeClearningNewsletter = config.getInt("TimeBeforeClearingNewsletter");
        newsletterScopeConfig = new NewsletterScopeConfig(config.getConfigurationSection("events"));
        var placeholdersSection = config.getConfigurationSection("placeholderString");
        falsePlaceholderString = placeholdersSection.getString("falseValue", "false");
        truePlaceholderString = placeholdersSection.getString("trueValue", "true");
        //Economy
        useStandaloneEconomy = config.getBoolean("UseTanEconomy", false);
        startingBalance = config.getDouble("StartingMoney", 100.0);
        maxPayRange = config.getDouble("maxPayDistance", 15);
        //Cosmetic
        allowTownTag = config.getBoolean("enableTownTag", false);
        prefixSize = new Range(
                config.getInt("tagMinSize", 3),
                config.getInt("tagMaxSize", 4)
        );
        townTagFormat = config.getString("townTagFormat", "&f[&l{townColor}{townTag}&r]");
        allowColorCode = config.getBoolean("EnablePlayerColorCode", false);
        baseCurrencyChar = config.getString("moneyIcon", "$");
        showCurrency = config.getBoolean("showCurrency", true);

        boundaryParticles = new BoundaryParticle(config.getConfigurationSection("boundaryParticles"));
        //Territory
        townCost = config.getInt("townCost", 1000);
        townMaxNameSize = config.getInt("TownNameSize", 45);
        townMaxDescriptionSize = config.getInt("TownDescSize", 55);
        regionCost = config.getInt("regionCost", 7500);
        regionMaxNameSize = config.getInt("RegionNameSize", 45);
        regionMaxDescriptionSize = config.getInt("RegionDescSize", 55);
        nationCost = config.getInt("nationCost", 50000);
        nationMaxNameSize = config.getInt("NationNameSize", 45);
        nationMaxDescriptionSize = config.getInt("NationDescSize", 55);
        maxRankSize = config.getInt("maxRanks", 9);
        rankNameSize = config.getInt("RankNameSize", 40);

        displayTerritoryColor = config.getBoolean("displayTerritoryNameWithOwnColor", false);
        territoryClaimBufferZone = config.getInt("TerritoryClaimBufferZone", 2);
        minimumNumberOfChunksUnclaimed = config.getInt("minimumNumberOfChunksUnclaimed", 5);
        percentageOfChunksUnclaimed = config.getDouble("percentageOfChunksUnclaimed", 10) / 100;
        preventOrphanChunks = config.getBoolean("preventUnclaimOrphanChunks", false);
        relationAfterSurrender = getRelation(config.getString("relationAfterSurrender","NEUTRAL"));
        mobChunkSpawnStorage = new MobChunkSpawnStorage(config.getConfigurationSection("CancelMobSpawnInTown"));

        enableNation = config.getBoolean("EnableNation", true);
        enableRegion = config.getBoolean("EnableRegion", true);
        changeTownNameCost = config.getInt("ChangeTownNameCost", 1000);
        changeNationNameCost = config.getInt("ChangeNationNameCost", 1000);
        changeRegionNameCost = config.getInt("ChangeRegionNameCost", 1000);
        nbDigits = config.getInt("DecimalDigits", 2);
        worldGuardOverrideWilderness = config.getBoolean("worldguard_override_wilderness", true);
        worldGuardOverrideTown = config.getBoolean("worldguard_override_town", true);
        worldGuardOverrideRegion = config.getBoolean("worldguard_override_region", true);
        worldGuardOverrideNation = config.getBoolean("worldguard_override_nation", worldGuardOverrideRegion);
        worldGuardOverrideLandmark = config.getBoolean("worldguard_override_landmark", true);
        claimLandmarkCost = config.getDouble("claimLandmarkCost", 500.0);
        if (claimLandmarkCost < 0.0) {
            claimLandmarkCost = 0.0;
        }


        landmarkClaimRequiresEncirclement = config.getBoolean("landmarkEncircleToCapture", true);

        claimAreaChunkLimit = config.getInt("claimAreaChunkLimit", 10000);

        //forts
        ConfigurationSection fortsSection = config.getConfigurationSection("Forts");
        if (fortsSection != null) {
            fortCost = fortsSection.getDouble("fortCost", 1000.0);
            fortProtectionRadius = fortsSection.getDouble("fortProtectionRadius", 50.0);
            fortCaptureRadius = fortsSection.getDouble("fortCaptureRadius", 10.0);
            fortMaxNameSize = fortsSection.getInt("fortNameSize", 25);
            useAsOutpost = fortsSection.getBoolean("useAsOutpost", true);
            fortCaptureTime = fortsSection.getInt("fortCaptureTime", 60);
            claimAllIfCaptured = fortsSection.getBoolean("claimAllIfCaptured", true);
        }

        maxPropertyNameSize = config.getInt("PropertyNameSize", 16);
        maxPropertyDescriptionSize = config.getInt("PropertyDescSize", 48);

        maxPropertySignMargin = config.getInt("maxPropertyMargin", 3);
        maxPropertySize = config.getInt("MaxPropertySize", 50000);
        payRentAtStart = config.getBoolean("payRentAtStart", true);
        propertyBoundaryParticles = getParticle(config, "propertyBoundaryParticles");
        enablePropertySignProtection = config.getBoolean("enablePropertySignProtection", true);

        //Attacks
        simpleWarMode = config.getBoolean("simpleWarMode");
        warDeclareCost = config.getInt("warDeclareCost", 1000);
        warRequiresUpgrade = config.getBoolean("warRequiresUpgrade", false);
        enableLeavingWars = config.getBoolean("enableLeavingWars", true);
        warTimeSlot = new WarTimeSlot(
                config.getStringList("allowedTimeSlotsWar"),
                config.getIntegerList("allowedDays")
        );
        warBoundaryRadius = config.getDouble("warBoundaryRadius", 16);
        notifyWhenEnemyEnterTerritory = config.getBoolean("notifyEnemyEnterTown", true);
        setCapitalAtCreation =  config.getBoolean("setCapitalAtCreation", true);

        relationsConstants = new EnumMap<>(TownRelation.class);
        allRelationBlacklistedCommands = new HashSet<>();
        ConfigurationSection relationsSection = config.getConfigurationSection("relationConstants");
        if (relationsSection != null) {
            for (TownRelation relation : TownRelation.values()) {
                ConfigurationSection relationSection = relationsSection.getConfigurationSection(relation.name().toLowerCase());
                if (relationSection != null) {
                    relationsConstants.put(relation, new RelationConstant(relationSection));
                    allRelationBlacklistedCommands.addAll(relationSection.getStringList("blockedCommands"));
                }
            }
        }
        adminApprovalForStartOfAttack = config.getBoolean("AdminApproval", false);

        capturePercentageToSurrender = config.getInt("capturePercentageToSurrender");
        captureCapitalBonusPercentage = config.getInt("captureCapitalBonusPercentage");
        permissionAtWars = new PermissionAtWars(config.getConfigurationSection("attackersPermissions"));
        attackDuration = config.getInt("WarDuration", 30);
        minTimeBeforeAttack = config.getInt("MinimumTimeBeforeAttack", 120);
        maxTimeBeforeAttack = config.getInt("MaximumTimeBeforeAttack", 4320);

        chunkCaptureTime = config.getInt("ChunkCaptureTime", 10);

        blacklistedCommandsDuringAttacks = config.getStringList("BlacklistedCommandsDuringAttacks");
        nbChunkToCaptureMax = config.getInt("MaximumChunkConquer", 0);
        if (nbChunkToCaptureMax == 0) {
            nbChunkToCaptureMax = Integer.MAX_VALUE;
        }
        tributeDuration = config.getInt("tributeDuration", 7);
        maxTributeAmount = config.getDouble("maxTributeAmount", 1000);


        onceStartCommands = config.getStringList("commandToExecuteOnceWhenAttackStart");
        onceEndCommands = config.getStringList("commandToExecuteOnceWhenAttackEnd");
        perPlayerStartCommands = config.getStringList("commandToExecutePerPlayerWhenAttackStart");
        perPlayerEndCommands = config.getStringList("commandToExecutePerPlayerWhenAttackEnd");

        //Claims
        noCheckIfEventCancelled = config.getBoolean("noCheckIfEventCancelled");
        chunkPermissionConfig = new ChunkPermissionConfig(config.getConfigurationSection("chunkPermissionConfig"));
        generalChunkSettings = new GeneralChunkSettings(config.getConfigurationSection("chunkGeneralSettings"));
        wildernessRules = new WildernessRules(config.getConfigurationSection("wildernessRules"));

        doublePermissionCheck = new DoublePermissionCheck(config.getConfigurationSection("doublePermissionCheck"));
        allowNonAdjacentChunksForRegion = config.getBoolean("RegionAllowNonAdjacentChunks", false);
        allowNonAdjacentChunksForTown = config.getBoolean("TownAllowNonAdjacentChunks", false);
        allowNonAdjacentChunksForNation = config.getBoolean("NationAllowNonAdjacentChunks", allowNonAdjacentChunksForRegion);

        //Landmarks
        landmarkStorageCapacity = config.getInt("landmarkStorageCapacity", 7);
        landmarkMaxNameSize = config.getInt("landmarkNameMaxSize", 25);
        chunkCapExceededStrategy = getChunkCapExtendedStrategy(config.getString("chunkCapExceededStrategy", "DELETE_EACH_DAY"));

        //Teleportation
        timeBeforeTeleport = config.getInt("timeBeforeTeleport", 5);
        cancelTeleportOnMoveHead = config.getBoolean("cancelTeleportOnMoveHead", false);
        cancelTeleportOnMovePosition = config.getBoolean("cancelTeleportOnMovePosition", true);
        cancelTeleportOnDamage = config.getBoolean("cancelTeleportOnDamage", true);
        allowShareOfTeleportation = config.getBoolean("allowShareOfTeleportation", true);
        allowFortTeleport = config.getBoolean("allowFortTeleport", true);
        allowFortTeleportDuringWar = config.getBoolean("allowFortTeleportDuringWar", false);

        //Storage
        useRedis = config.getString("inGameStorageType", "RAM").equalsIgnoreCase("redis");
        redisConfig = new RedisConfig(
                config.getString("redis_config.host"),
                config.getInt("redis_config.port"),
                config.getString("redis_config.username"),
                config.getString("redis_config.password")
        );

        //Upgrade
        upgradeStorage = new NewUpgradeStorage(upgradeConfig);
        townMaxLevel = upgradeConfig.getInt("TownMaxLevel", 10);
        regionMaxLevel = upgradeConfig.getInt("RegionMaxLevel", 10);
        nationMaxLevel = upgradeConfig.getInt("NationMaxLevel", 10);
        upgradeExpression = new UpgradeExpression(upgradeConfig);
    }

    private static TownRelation getRelation(String relationAfterSurrender) {
        return switch (relationAfterSurrender.toUpperCase()){
            case "ALLIANCE" -> TownRelation.ALLIANCE;
            case "NON_AGGRESSION" -> TownRelation.NON_AGGRESSION;
            case "EMBARGO" -> TownRelation.EMBARGO;
            case "HOSTILE" -> TownRelation.WAR;
            default -> TownRelation.NEUTRAL;
        };
    }

    /**
     * Depending on the config value, return the Particle enum.
     * In case the config is wrong or the particles does not exist in the used version of Minecraft,
     * return DRAGON_BREATH as default.
     * @param config    The configuration file
     * @param key       The key to get the particle name from
     * @return  The Particle enum, or DRAGON_BREATH if not found
     */
    private static Particle getParticle(FileConfiguration config, String key) {
        String particleName = config.getString(key, "DRAGON_BREATH").toUpperCase();
        Particle particle;
        try {
            particle = Particle.valueOf(particleName);
        } catch (IllegalArgumentException e) {
            particle = Particle.DRAGON_BREATH;
        }
        return particle;
    }

    private static ChunkCapExtendedStrategy getChunkCapExtendedStrategy(String chunkCapExceededStrategy) {
        ChunkCapExtendedStrategy strategy;
        try {
            strategy = ChunkCapExtendedStrategy.valueOf(chunkCapExceededStrategy);
        } catch (IllegalArgumentException e) {
            strategy = ChunkCapExtendedStrategy.DELETE_EACH_DAY;
        }
        return strategy;
    }

    public static boolean onlineMode() {
        return onlineMode;
    }

    public static DatabaseConstants databaseConstants() {
        return databaseConstants;
    }

    public static int getDailyTaskHour() {
        return dailyTaskHour;
    }

    public static int getDailyTaskMinute() {
        return dailyTaskMinute;
    }

    public static int getNbDaysBeforeClearningTransactions() {
        return nbDaysBeforeClearningTransactions;
    }

    public static int getNbDaysBeforeClearningNewsletter() {
        return nbDaysBeforeClearningNewsletter;
    }

    public static NewsletterScopeConfig getNewsletterScopeConfig() {
        return newsletterScopeConfig;
    }

    public static String getFalsePlaceholderString() {
        return falsePlaceholderString;
    }

    public static String getTruePlaceholderString() {
        return truePlaceholderString;
    }

    public static boolean displayTerritoryColor() {
        return displayTerritoryColor;
    }

    public static int territoryClaimBufferZone() {
        return territoryClaimBufferZone;
    }

    public static int getMinimumNumberOfChunksUnclaimed() {
        return minimumNumberOfChunksUnclaimed;
    }

    public static double getPercentageOfChunksUnclaimed() {
        return percentageOfChunksUnclaimed;
    }

    public static boolean preventOrphanChunks() {
        return preventOrphanChunks;
    }

    public static TownRelation getRelationAfterSurrender() {
        return relationAfterSurrender;
    }

    public static MobChunkSpawnStorage getMobChunkSpawnStorage() {
        return mobChunkSpawnStorage;
    }

    public static Range getPrefixSize() {
        return prefixSize;
    }

    public static String getTownTagFormat() {
        return townTagFormat;
    }

    public static BoundaryParticle getBoundaryParticles() {
        return boundaryParticles;
    }

    public static boolean enableNation() {
        return enableNation && enableRegion;
    }

    public static boolean enableRegion() {
        return enableRegion;
    }

    public static int getChangeTerritoryNameCost(Territory territoryData) {
        if (territoryData instanceof Town) {
            return changeTownNameCost;
        }
        if (territoryData instanceof Nation) {
            return changeNationNameCost;
        }
        if (territoryData instanceof Region) {
            return changeRegionNameCost;
        }
        return changeTownNameCost;
    }

    public static int getNbDigits() {
        return nbDigits;
    }

    public static boolean isWorldGuardEnabledFor(ChunkType chunkType) {
        return switch (chunkType) {
            case WILDERNESS -> worldGuardOverrideWilderness;
            case TOWN -> worldGuardOverrideTown;
            case REGION -> worldGuardOverrideRegion;
            case NATION -> worldGuardOverrideNation;
            case LANDMARK -> worldGuardOverrideLandmark;
        };
    }

    public static double getClaimLandmarkCost() {
        return claimLandmarkCost;
    }

    public static boolean isLandmarkClaimRequiresEncirclement() {
        return landmarkClaimRequiresEncirclement;
    }

    public static int getClaimAreaChunkLimit() {
        return claimAreaChunkLimit;
    }

    public static double getFortCost() {
        return fortCost;
    }

    public static double getFortProtectionRadius() {
        return fortProtectionRadius;
    }

    public static int getFortMaxNameSize() {
        return fortMaxNameSize;
    }

    public static double getFortCaptureRadius() {
        return fortCaptureRadius;
    }

    public static boolean enableFortOutpost() {
        return useAsOutpost;
    }

    public static int getFortCaptureTime() {
        return fortCaptureTime;
    }

    public static boolean isClaimAllIfCaptured() {
        return claimAllIfCaptured;
    }

    public static int getMaxPropertyNameSize() {
        return maxPropertyNameSize;
    }

    public static int getMaxPropertyDescriptionSize() {
        return maxPropertyDescriptionSize;
    }

    public static int getMaxPropertySignMargin() {
        return maxPropertySignMargin;
    }

    public static int getMaxPropertySize() {
        return maxPropertySize;
    }

    public static Particle getPropertyBoundaryParticles() {
        return propertyBoundaryParticles;
    }

    public static boolean enablePropertySignProtection() {
        return enablePropertySignProtection;
    }

    public static boolean shouldPayRentAtStart() {
        return payRentAtStart;
    }

    public static boolean isSimpleWarMode() {
        return simpleWarMode;
    }

    public static boolean canLeaveWars() {
        return enableLeavingWars;
    }

    public static WarTimeSlot getWarTimeSlot() {
        return warTimeSlot;
    }

    public static double getWarBoundaryRadius() {
        return warBoundaryRadius;
    }

    public static boolean notifyWhenEnemyEnterTerritory() {
        return notifyWhenEnemyEnterTerritory;
    }

    public static boolean shouldSetCapitalAtCreation() {
        return setCapitalAtCreation;
    }

    /**
     * @return Attack duration, in minutes
     */
    public static int getAttackDuration() {
        return attackDuration;
    }

    public static int getMaxTimeBeforeAttack() {
        return maxTimeBeforeAttack;
    }

    public static int getMinTimeBeforeAttack() {
        return minTimeBeforeAttack;
    }

    public static int getChunkCaptureTime(){
        return chunkCaptureTime;
    }

    public static List<String> getBlacklistedCommandsDuringAttacks() {
        return blacklistedCommandsDuringAttacks;
    }

    public static InteractionStatus getChunkSettings(GeneralChunkSetting generalChunkSetting) {
        return generalChunkSettings.getAction(generalChunkSetting);
    }

    public static boolean noCheckIfEventCancelled() {
        return noCheckIfEventCancelled;
    }

    public static ChunkPermissionConfig getChunkPermissionConfig(){
        return chunkPermissionConfig;
    }

    public static WildernessRules getWildernessRules() {
        return wildernessRules;
    }

    public static DoublePermissionCheck getDoublePermissionCheck() {
        return doublePermissionCheck;
    }

    public static boolean allowNonAdjacentChunksFor(TanTerritory territoryData) {

        ChunkType chunkType = switch (territoryData){
            case TownData ignored -> ChunkType.TOWN;
            case RegionData ignored -> ChunkType.REGION;
            case NationData ignored -> ChunkType.NATION;
            default -> throw new IllegalArgumentException("Unknown territory data type: " + territoryData.getClass().getName());
        };

        return allowNonAdjacentChunksFor(chunkType);
    }

    public static boolean allowNonAdjacentChunksFor(ChunkType chunkType) {

        switch (chunkType){
            case TOWN -> {
                return allowNonAdjacentChunksForTown;
            }
            case REGION -> {
                return allowNonAdjacentChunksForRegion;
            }
            case NATION -> {
                return allowNonAdjacentChunksForNation;
            }
            default -> {
                return false;
            }
        }
    }

    public static boolean useStandaloneEconomy() {
        return useStandaloneEconomy;
    }

    public static double getStartingBalance() {
        return startingBalance;
    }

    public static double getMaxPayRange() {
        return maxPayRange;
    }

    public static boolean enableTownTag() {
        return allowTownTag;
    }

    public static boolean enableColorUsernames() {
        return allowColorCode;
    }

    public static String getBaseCurrencyChar() {
        return baseCurrencyChar;
    }

    public static boolean shouldShowCurrency() {
        return showCurrency;
    }

    public static int getTownCost() {
        return townCost;
    }

    public static int getTownMaxNameSize() {
        return townMaxNameSize;
    }

    public static int getTownMaxDescriptionSize() {
        return townMaxDescriptionSize;
    }

    public static int getNationCost() {
        return nationCost;
    }

    public static int getNationMaxNameSize() {
        return nationMaxNameSize;
    }

    public static int getNationMaxDescriptionSize() {
        return nationMaxDescriptionSize;
    }

    public static int getRegionCost() {
        return regionCost;
    }

    public static int getRegionMaxNameSize(){
        return regionMaxNameSize;
    }

    public static int getRegionMaxDescriptionSize(){
        return regionMaxDescriptionSize;
    }

    public static int getMaxRankSize() {
        return maxRankSize;
    }

    public static int getRankNameSize() {
        return rankNameSize;
    }

    public static RelationConstant getRelationConstants(TownRelation relation) {
        return relationsConstants.getOrDefault(relation, relationsConstants.get(TownRelation.NEUTRAL));
    }

    public static Set<String> getAllRelationBlacklistedCommands() {
        return allRelationBlacklistedCommands;
    }

    public static boolean adminApprovalForStartOfAttack() {
        return adminApprovalForStartOfAttack;
    }

    public static int getCapturePercentageToSurrender() {
        return capturePercentageToSurrender;
    }

    public static int getCaptureCapitalBonusPercentage() {
        return captureCapitalBonusPercentage;
    }

    public static PermissionAtWars getPermissionAtWars() {
        return permissionAtWars;
    }

    /** If true, a town can only declare wars after buying an upgrade with the UNLOCK_WAR_DECLARATION benefit. */
    public static boolean isWarRequiringUpgrade() {
        return warRequiresUpgrade;
    }

    public static int getWarDeclareCost() {
        return warDeclareCost;
    }

    public static List<String> getPerPlayerEndCommands() {
        return perPlayerEndCommands;
    }

    public static int getNbChunkToCaptureMax() {
        return nbChunkToCaptureMax;
    }

    public static int getTributeDuration() {
        return tributeDuration;
    }

    public static double getMaxTributeAmount() {
        return maxTributeAmount;
    }

    public static List<String> getPerPlayerStartCommands() {
        return perPlayerStartCommands;
    }

    public static List<String> getOnceEndCommands() {
        return onceEndCommands;
    }

    public static List<String> getOnceStartCommands() {
        return onceStartCommands;
    }

    public static int getLandmarkStorageCapacity() {
        return landmarkStorageCapacity;
    }

    public static int getLandmarkMaxNameSize() {
        return landmarkMaxNameSize;
    }

    public static ChunkCapExtendedStrategy getChunkCapExceededStrategy() {
        return chunkCapExceededStrategy;
    }

    public static boolean isCancelTeleportOnDamage() {
        return cancelTeleportOnDamage;
    }

    public static boolean allowShareOfTeleportation() {
        return allowShareOfTeleportation;
    }

    public static boolean allowFortTeleport() {
        return allowFortTeleport;
    }

    public static boolean allowFortTeleportDuringWar() {
        return allowFortTeleportDuringWar;
    }

    public static boolean isUseRedis() {
        return useRedis;
    }

    public static RedisConfig getRedisConfig() {
        return redisConfig;
    }

    public static NewUpgradeStorage getUpgradeStorage() {
        return upgradeStorage;
    }

    public static int getTerritoryMaxLevel(Territory territoryData){
        if(territoryData instanceof Town){
            return townMaxLevel;
        }
        if(territoryData instanceof Nation){
            return nationMaxLevel;
        }
        return regionMaxLevel;
    }

    public static UpgradeExpression getUpgradeExpression() {
        return upgradeExpression;
    }

    public static boolean isCancelTeleportOnMovePosition() {
        return cancelTeleportOnMovePosition;
    }

    public static boolean isCancelTeleportOnMoveHead() {
        return cancelTeleportOnMoveHead;
    }

    public static int getTimeBeforeTeleport() {
        return timeBeforeTeleport;
    }
}
