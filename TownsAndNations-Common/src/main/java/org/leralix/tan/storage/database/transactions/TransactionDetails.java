package org.leralix.tan.storage.database.transactions;

/**
 * Keys of the {@link TransactionRecord#details()} map. Stored in database: never rename a value.
 */
public enum TransactionDetails {

    PROPERTY_ID,
    TAX,
    UPGRADE_ID,
    NEW_LEVEL,
    COST_PER_CHUNK,
    NUMBER_OF_CHUNKS;
}
