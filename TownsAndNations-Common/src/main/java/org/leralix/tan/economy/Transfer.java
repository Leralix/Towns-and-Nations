package org.leralix.tan.economy;

import org.jetbrains.annotations.Nullable;
import org.leralix.tan.storage.database.transactions.TransactionDetails;
import org.leralix.tan.storage.database.transactions.TransactionRecord;
import org.leralix.tan.storage.database.transactions.TransactionType;

import java.util.HashMap;
import java.util.Map;

/**
 * A money movement being prepared. Created with {@link TreasuryService#transfer(TransactionType, double)},
 * then finished with {@link #execute()} (move the money and record it) or {@link #recordOnly()}.
 * <p>
 * The payer gives {@code amount}, the receiver gets {@code amount - fee} and the fee receiver gets {@code fee}.
 * A missing payer or receiver is the server: money is created or destroyed.
 */
public final class Transfer {

    private final TreasuryService treasury;
    private final TransactionType type;
    private final double amount;

    private @Nullable MoneyAccount from;
    private @Nullable MoneyAccount to;
    private @Nullable MoneyAccount feeTo;
    private double fee;
    private boolean success = true;
    private final Map<TransactionDetails, String> details = new HashMap<>();

    Transfer(TreasuryService treasury, TransactionType type, double amount) {
        if (type == TransactionType.ALL) {
            throw new IllegalArgumentException("ALL is a filter, not a transaction type");
        }
        this.treasury = treasury;
        this.type = type;
        this.amount = amount;
    }

    /** Account paying the amount. Leave unset if the money comes from the server. */
    public Transfer from(@Nullable MoneyAccount from) {
        this.from = from;
        return this;
    }

    /** Account receiving the amount minus the fee. Leave unset if the money goes to the server. */
    public Transfer to(@Nullable MoneyAccount to) {
        this.to = to;
        return this;
    }

    /** Part of the amount going to another account (tax on a property sale for example). */
    public Transfer fee(@Nullable MoneyAccount feeTo, double fee) {
        this.feeTo = feeTo;
        this.fee = fee;
        return this;
    }

    /** Type specific data shown in the history. Null values are ignored. */
    public Transfer detail(TransactionDetails key, @Nullable Object value) {
        if (value != null) {
            details.put(key, value.toString());
        }
        return this;
    }

    /** Mark the transaction as not successful: the payer could not pay the full amount. */
    public Transfer failed() {
        this.success = false;
        return this;
    }

    /** Move the money between the accounts and record the transaction. */
    public void execute() {
        if (from != null) {
            from.withdraw(amount);
        }
        if (to != null) {
            to.deposit(amount - fee);
        }
        if (feeTo != null && fee != 0) {
            feeTo.deposit(fee);
        }
        recordOnly();
    }

    /** Record the transaction without moving any money (a payment that could not happen). */
    public void recordOnly() {
        treasury.record(new TransactionRecord(
                0,
                System.currentTimeMillis(),
                type,
                amount,
                fee,
                from == null ? null : from.getAccountID(),
                to == null ? null : to.getAccountID(),
                feeTo == null ? null : feeTo.getAccountID(),
                success,
                details
        ));
    }
}
