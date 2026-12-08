package org.leralix.tan.economy;

import org.bukkit.OfflinePlayer;
import org.leralix.tan.data.building.property.owner.PlayerOwned;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.storage.database.transactions.TransactionManager;
import org.leralix.tan.storage.database.transactions.TransactionRecord;
import org.leralix.tan.storage.database.transactions.TransactionType;
import org.leralix.tan.storage.stored.PlayerDataStorage;
import org.leralix.tan.utils.gameplay.TerritoryUtil;
import org.tan.api.interfaces.buildings.TanOwner;

/**
 * Single entry point to move money between players and territories.
 * Every movement made through a {@link Transfer} is recorded in the transaction ledger.
 * <pre>{@code
 * treasury.transfer(TransactionType.DONATION, amount)
 *         .from(treasury.account(player))
 *         .to(treasury.account(territory))
 *         .execute();
 * }</pre>
 */
public class TreasuryService {

    private final TransactionManager transactionManager;
    private final PlayerDataStorage playerDataStorage;

    public TreasuryService(TransactionManager transactionManager, PlayerDataStorage playerDataStorage) {
        this.transactionManager = transactionManager;
        this.playerDataStorage = playerDataStorage;
    }

    public Transfer transfer(TransactionType type, double amount) {
        return new Transfer(this, type, amount);
    }

    /**
     * Record a balance change made by an admin. The balance must already be changed:
     * setting a balance cannot always be done through deposits (Vault refuses negative deposits).
     *
     * @param account Modified account
     * @param delta   Difference between the new and the old balance
     */
    public void recordAdminAdjustment(MoneyAccount account, double delta) {
        transfer(TransactionType.ADMIN_ADJUSTMENT, delta).to(account).recordOnly();
    }

    void record(TransactionRecord transactionRecord) {
        transactionManager.register(transactionRecord);
    }

    public MoneyAccount account(Territory territory) {
        return new TerritoryMoneyAccount(territory);
    }

    /**
     * Player account. Goes through the economy plugin (Vault) if there is one.
     */
    public MoneyAccount account(ITanPlayer player) {
        return new PlayerMoneyAccount(player);
    }

    public MoneyAccount account(OfflinePlayer player) {
        return account(playerDataStorage.get(player));
    }

    /**
     * Account of a property owner: the player or the territory owning it.
     * @return The account, or null if the owning territory no longer exists (money goes to the server).
     */
    public MoneyAccount account(TanOwner owner) {
        if (owner instanceof PlayerOwned) {
            return account(playerDataStorage.get(owner.getID()));
        }
        Territory territory = TerritoryUtil.getTerritory(owner.getID());
        return territory == null ? null : account(territory);
    }
}
