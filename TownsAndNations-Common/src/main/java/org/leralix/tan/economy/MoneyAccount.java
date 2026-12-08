package org.leralix.tan.economy;

/**
 * Something holding money: a player or a territory.
 * Obtained from {@link TreasuryService}, used as the payer or receiver of a {@link Transfer}.
 */
public interface MoneyAccount {

    /**
     * @return The ID stored in the transaction ledger: player UUID or territory ID
     */
    String getAccountID();

    double getBalance();

    void deposit(double amount);

    void withdraw(double amount);
}
