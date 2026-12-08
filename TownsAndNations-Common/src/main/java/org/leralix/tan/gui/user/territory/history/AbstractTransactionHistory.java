package org.leralix.tan.gui.user.territory.history;

import org.leralix.tan.storage.database.transactions.TransactionRecord;
import org.leralix.tan.TownsAndNations;
import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.leralix.tan.gui.IteratorGUI;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.storage.database.transactions.GenericTransaction;
import org.leralix.tan.storage.database.transactions.EntityScope;
import org.leralix.tan.storage.database.transactions.TransactionType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class AbstractTransactionHistory extends IteratorGUI {

    /** Most recent transactions loaded in the menu. Older ones stay in database until purged. */
    private static final int MAX_TRANSACTIONS_DISPLAYED = 1000;

    private TransactionType transactionType;
    private final Consumer<Player> guiCallback;

    protected AbstractTransactionHistory(Player player, Consumer<Player> guiCallback) {
        this(player, guiCallback, TransactionType.ALL);
    }

    protected AbstractTransactionHistory(Player player, Consumer<Player> guiCallback, TransactionType transactionType) {
        super(player, Lang.HEADER_HISTORY, 6);
        this.guiCallback = guiCallback;
        this.transactionType = transactionType;
    }


    @Override
    public void open() {
        iterator(getTransactions(), guiCallback);
        gui.setItem(6, 5, getNextScopeButton());
        gui.open(player);
    }

    private @NotNull GuiItem getNextScopeButton() {
        return getNextScopeButton(
                iconManager,
                this,
                transactionType,
                newValue -> transactionType = newValue,
                langType,
                player
        );
    }

    protected abstract EntityScope getScope();

    private List<GuiItem> getTransactions() {

        List<GuiItem> res = new ArrayList<>();
        var transactions = fetchTransactions();

        for (GenericTransaction transaction : transactions) {
            res.add(transaction.getIcon(iconManager, player, langType));
        }
        return res;
    }

    protected List<GenericTransaction> fetchTransactions() {
        List<GenericTransaction> transactions = new ArrayList<>();
        for (TransactionRecord transactionRecord : TownsAndNations.getPlugin().getTransactionManager()
                .getTransactionsOf(getID(), transactionType, MAX_TRANSACTIONS_DISPLAYED)) {
            transactions.add(new GenericTransaction(transactionRecord));
        }
        return transactions;
    }

    protected abstract String getID();
}
