package org.leralix.tan.storage.database.transactions;

import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * One row of the transaction ledger ({@code tan_transaction} table).
 * <p>
 * Money flow: {@code fromId} pays {@code amount}, {@code toId} receives {@code amount - fee}
 * and {@code feeToId} receives {@code fee}. A {@code null} account is the server
 * (money created or destroyed).
 *
 * @param id        Database ID, 0 if the record has not been stored yet
 * @param timestamp Epoch milliseconds
 * @param type      Kind of transaction
 * @param amount    Total amount paid by {@code fromId}
 * @param fee       Part of the amount going to {@code feeToId} (taxes on properties...)
 * @param fromId    Paying account (player UUID or territory ID), null for the server
 * @param toId      Receiving account, null for the server
 * @param feeToId   Account receiving the fee, null if none
 * @param success   False if the payer could not pay the full amount
 * @param details   Type specific data (property ID, upgrade level...)
 */
public record TransactionRecord(
        long id,
        long timestamp,
        TransactionType type,
        double amount,
        double fee,
        @Nullable String fromId,
        @Nullable String toId,
        @Nullable String feeToId,
        boolean success,
        Map<TransactionDetails, String> details
) {

    public TransactionRecord {
        details = details == null ? Map.of() : Map.copyOf(details);
    }

    public @Nullable String detail(TransactionDetails key) {
        return details.get(key);
    }

    public double detailAsDouble(TransactionDetails key) {
        String value = details.get(key);
        if (value == null) {
            return 0;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public int detailAsInt(TransactionDetails key) {
        return (int) detailAsDouble(key);
    }
}
