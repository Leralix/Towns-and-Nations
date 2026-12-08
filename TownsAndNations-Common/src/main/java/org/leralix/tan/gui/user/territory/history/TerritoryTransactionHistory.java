package org.leralix.tan.gui.user.territory.history;

import org.bukkit.entity.Player;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.storage.database.transactions.GenericTransaction;
import org.leralix.tan.storage.database.transactions.EntityScope;
import org.leralix.tan.storage.database.transactions.TransactionType;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public class TerritoryTransactionHistory extends AbstractTransactionHistory {

    /** Daily transactions shown as one entry per day. */
    private static final Set<TransactionType> GROUPED_BY_DAY = EnumSet.of(
            TransactionType.TAXES,
            TransactionType.TERRITORY_TAX,
            TransactionType.SALARY
    );

    private final Territory territoryData;

    public TerritoryTransactionHistory(
            Player player,
            Territory territoryData,
            Consumer<Player> guiCallback
    ){
        super(player, guiCallback);
        this.territoryData = territoryData;
        open();
    }

    public TerritoryTransactionHistory(
            Player player,
            Territory territoryData,
            TransactionType transactionType,
            Consumer<Player> guiCallback
    ){
        super(player, guiCallback, transactionType);
        this.territoryData = territoryData;
        open();
    }


    @Override
    protected EntityScope getScope() {
        return EntityScope.TERRITORY;
    }

    @Override
    protected String getID() {
        return territoryData.getID();
    }

    @Override
    protected List<GenericTransaction> fetchTransactions() {
        List<GenericTransaction> result = new ArrayList<>();
        Map<TransactionType, Map<LocalDate, List<GenericTransaction>>> dailyGroups = new EnumMap<>(TransactionType.class);

        for (GenericTransaction transaction : super.fetchTransactions()) {
            if (GROUPED_BY_DAY.contains(transaction.getType())) {
                dailyGroups.computeIfAbsent(transaction.getType(), type -> new LinkedHashMap<>())
                        .computeIfAbsent(new Date(transaction.getDate()).toLocalDate(), day -> new ArrayList<>())
                        .add(transaction);
            } else {
                result.add(transaction);
            }
        }

        for (Map<LocalDate, List<GenericTransaction>> groupsOfType : dailyGroups.values()) {
            for (List<GenericTransaction> dailyTransactions : groupsOfType.values()) {
                result.add(GenericTransaction.dailyGroup(getID(), dailyTransactions));
            }
        }

        result.sort(Comparator.comparing(GenericTransaction::getDate).reversed());
        return result;
    }
}
