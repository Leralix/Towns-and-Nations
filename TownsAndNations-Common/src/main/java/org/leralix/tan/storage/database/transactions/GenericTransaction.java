package org.leralix.tan.storage.database.transactions;

import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import org.leralix.tan.data.building.property.PropertyData;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.data.territory.Town;
import org.leralix.tan.data.upgrade.Upgrade;
import org.leralix.tan.gui.cosmetic.IconManager;
import org.leralix.tan.gui.cosmetic.type.IconBuilder;
import org.leralix.tan.lang.FilledLang;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.lang.Placeholder;
import org.leralix.tan.utils.constants.Constants;
import org.leralix.tan.utils.gameplay.TerritoryUtil;
import org.leralix.tan.utils.text.DateUtil;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Display of a {@link TransactionRecord} in the history menus, for every transaction type.
 * <p>
 * Lines are shown depending on what the record contains: payer, receiver, property, upgrade,
 * chunk upkeep, tax. A missing payer or receiver is the server and is not shown.
 * A transaction can also group several transactions of the same day (see {@link #dailyGroup}).
 */
public final class GenericTransaction {

    private static final int MAX_GROUPED_LINES = 15;

    private final TransactionRecord transactionRecord;

    /** Transactions grouped in this one, empty for a single transaction. */
    private final List<GenericTransaction> groupedTransactions;

    /** Account from which a grouped transaction is seen: each line shows the other party. */
    private final @Nullable String viewerID;

    public GenericTransaction(TransactionRecord transactionRecord) {
        this(transactionRecord, List.of(), null);
    }

    private GenericTransaction(TransactionRecord transactionRecord, List<GenericTransaction> groupedTransactions, @Nullable String viewerID) {
        this.transactionRecord = transactionRecord;
        this.groupedTransactions = groupedTransactions;
        this.viewerID = viewerID;
    }

    /**
     * Group transactions of the same type and day in a single history entry, its amount being their total.
     *
     * @param viewerID     Account whose history is displayed
     * @param transactions Transactions to group, most recent first. Must not be empty.
     */
    public static GenericTransaction dailyGroup(String viewerID, List<GenericTransaction> transactions) {
        GenericTransaction first = transactions.getFirst();
        double total = transactions.stream().mapToDouble(GenericTransaction::getAmount).sum();
        TransactionRecord groupRecord = new TransactionRecord(0, first.getDate(), first.getType(), total,
                0, null, null, null, true, Map.of());
        return new GenericTransaction(groupRecord, List.copyOf(transactions), viewerID);
    }

    public long getDate() {
        return transactionRecord.timestamp();
    }

    public TransactionType getType() {
        return transactionRecord.type();
    }

    public double getAmount() {
        return transactionRecord.amount();
    }

    public GuiItem getIcon(IconManager iconManager, Player player, LangType langType) {
        TransactionType type = getType();
        IconBuilder icon = iconManager.get(type.getIconKey())
                .setName(Lang.TRANSACTION_GENERIC_NAME.get(type.getDisplayName()).translate(langType));

        if (!groupedTransactions.isEmpty()) {
            icon.addDescription(Lang.TRANSACTION_DATE.get(DateUtil.getRelativeTimeDescription(getDate())));
            icon.addDescription(Lang.TRANSACTION_AMOUNT.get(Double.toString(getAmount())));
            groupedTransactions.stream()
                    .limit(MAX_GROUPED_LINES)
                    .forEach(transaction -> icon.addDescription(transaction.getGroupedLine(viewerID, langType)));
            return icon.asGuiItem(player, langType);
        }

        String fromID = transactionRecord.fromId();
        String toID = transactionRecord.toId();
        String feeToID = transactionRecord.feeToId();

        if (fromID != null) {
            icon.addDescription(Lang.TRANSACTION_FROM.get(getName(fromID, langType)));
        }
        if (toID != null) {
            icon.addDescription(Lang.TRANSACTION_TO.get(getName(toID, langType)));
        }

        String propertyID = transactionRecord.detail(TransactionDetails.PROPERTY_ID);
        if (propertyID != null) {
            // The town of the property collects the fee (sale, rent) or receives the payment (creation)
            String townID = feeToID != null ? feeToID : toID;
            icon.addDescription(Lang.TRANSACTION_PROPERTY.get(getPropertyName(townID, propertyID, langType)));
        }

        String upgradeID = transactionRecord.detail(TransactionDetails.UPGRADE_ID);
        if (upgradeID != null) {
            icon.addDescription(Lang.TRANSACTION_UPGRADE.get(
                    getUpgradeName(fromID, upgradeID),
                    Lang.of(Integer.toString(transactionRecord.detailAsInt(TransactionDetails.NEW_LEVEL)))));
        }

        if (transactionRecord.detail(TransactionDetails.NUMBER_OF_CHUNKS) != null) {
            icon.addDescription(Lang.CHUNK_UPKEEP_INFO.get(
                    Integer.toString(transactionRecord.detailAsInt(TransactionDetails.NUMBER_OF_CHUNKS)),
                    Double.toString(transactionRecord.detailAsDouble(TransactionDetails.COST_PER_CHUNK))));
        }

        String amount = Double.toString(getAmount());
        icon.addDescription(transactionRecord.success()
                ? Lang.TRANSACTION_AMOUNT.get(amount)
                : Lang.TRANSACTION_FAILED_NOT_ENOUGH_MONEY.get(amount));

        String tax = transactionRecord.detail(TransactionDetails.TAX);
        if (feeToID != null) {
            icon.addDescription(Lang.TRANSACTION_TAX.get(
                    Double.toString(transactionRecord.detailAsDouble(TransactionDetails.TAX)),
                    Double.toString(transactionRecord.fee())));
        } else if (tax != null) {
            icon.addDescription(Lang.TRANSACTION_FLAT_TAX.get(tax));
        }

        icon.addDescription(Lang.TRANSACTION_DATE.get(DateUtil.getRelativeTimeDescription(getDate())));
        return icon.asGuiItem(player, langType);
    }

    /**
     * @return The line shown in a daily group: the other party of the transaction and the amount.
     */
    private FilledLang getGroupedLine(@Nullable String viewerID, LangType langType) {
        String otherParty = transactionRecord.fromId() != null && transactionRecord.fromId().equals(viewerID)
                ? transactionRecord.toId()
                : transactionRecord.fromId();
        String name = getName(otherParty, langType);
        String amount = Double.toString(getAmount());
        return transactionRecord.success()
                ? Lang.TRANSACTION_DAILY.get(name, amount)
                : Lang.TRANSACTION_DAILY_NOT_ENOUGH_MONEY.get(name, amount);
    }

    /**
     * @param id Player UUID or territory ID
     * @return The colored name of the territory or the name of the player
     */
    private static String getName(@Nullable String id, LangType langType) {
        if (id != null && (id.startsWith("T") || id.startsWith("R") || id.startsWith("N"))) {
            Territory territory = TerritoryUtil.getTerritory(id);
            return territory == null ? Lang.TERRITORY_NOT_FOUND.translate(langType) : territory.getColoredName();
        }
        return getPlayerName(id, langType);
    }

    private static String getPlayerName(@Nullable String playerID, LangType langType) {
        if (playerID == null) {
            return Lang.PLAYER_NOT_FOUND.translate(langType);
        }
        try {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(UUID.fromString(playerID));
            String playerName = offlinePlayer.getName();
            return playerName == null ? Lang.PLAYER_NOT_FOUND.translate(langType) : playerName;
        } catch (IllegalArgumentException e) {
            return Lang.PLAYER_NOT_FOUND.translate(langType);
        }
    }

    private static String getPropertyName(@Nullable String townID, String propertyID, LangType langType) {
        // As of 0.16.1, Region canot have properties.
        if (townID != null && TerritoryUtil.getTerritory(townID) instanceof Town town) {
            PropertyData propertyData = town.getPropertyDataMap().get(propertyID);
            return propertyData == null ? Lang.PROPERTY_NOT_FOUND.translate(langType) : propertyData.getName();
        }
        return Lang.PROPERTY_NOT_FOUND.translate(langType);
    }

    private static Placeholder getUpgradeName(@Nullable String territoryID, String upgradeID) {
        Territory territory = territoryID == null ? null : TerritoryUtil.getTerritory(territoryID);
        if (territory == null) {
            return Lang.TERRITORY_NOT_FOUND;
        }
        Upgrade upgrade = Constants.getUpgradeStorage().getUpgrade(territory, upgradeID);
        return upgrade == null ? Lang.UPGRADE_NOT_FOUND : upgrade.getName();
    }
}
