package org.leralix.tan.commands.player;

import org.leralix.tan.storage.database.transactions.TransactionManager;
import org.leralix.tan.war.cosmetic.BoundaryRegister;
import org.leralix.tan.storage.PlayerAutoClaimStorage;
import org.leralix.tan.storage.invitation.TownInviteDataStorage;
import org.leralix.tan.storage.TeleportationRegister;
import org.leralix.lib.commands.CommandManager;
import org.leralix.lib.commands.MainHelpCommand;
import org.leralix.tan.commands.player.claim.AutoClaimCommand;
import org.leralix.tan.commands.player.claim.ClaimAreaCommand;
import org.leralix.tan.commands.player.claim.ClaimCommand;
import org.leralix.tan.commands.player.claim.UnclaimCommand;
import org.leralix.tan.commands.player.territory.DepositCommand;
import org.leralix.tan.commands.player.territory.TeleportCommand;
import org.leralix.tan.commands.player.territory.TrustCommand;
import org.leralix.tan.commands.player.territory.UntrustCommand;
import org.leralix.tan.storage.LocalChatStorage;
import org.leralix.tan.storage.MinimapManager;
import org.leralix.tan.storage.stored.*;
import org.leralix.tan.utils.constants.Constants;

public class PlayerCommandManager extends CommandManager {

    public PlayerCommandManager(
            PlayerDataStorage playerDataStorage,
            TownStorage townStorage,
            RegionStorage regionStorage,
            NationStorage nationStorage,
            FortStorage fortStorage,
            ClaimStorage claimStorage,
            LocalChatStorage localChatStorage,
            MinimapManager minimapManager,
            BoundaryRegister boundaryRegister,
            PlayerAutoClaimStorage playerAutoClaimStorage,
            TownInviteDataStorage townInviteDataStorage,
            TeleportationRegister teleportationRegister,
            TransactionManager transactionManager
    ){
        super("tan.base.commands");
        addSubCommand(new InvitePlayerCommand(playerDataStorage, townStorage, townInviteDataStorage));
        addSubCommand(new JoinTownCommand(playerDataStorage, townStorage, townInviteDataStorage));
        addSubCommand(new ClaimCommand(playerDataStorage));
        addSubCommand(new EnableBoundaryCommand(playerDataStorage, boundaryRegister));
        addSubCommand(new UnclaimCommand(playerDataStorage));
        addSubCommand(new MapCommand(playerDataStorage));
        addSubCommand(new SeeBalanceCommand(playerDataStorage));
        addSubCommand(new PayCommand(Constants.getMaxPayRange(), playerDataStorage, transactionManager));
        addSubCommand(new OpenGuiCommand(playerDataStorage));
        addSubCommand(new OpenNewsletterCommand(playerDataStorage));
        addSubCommand(new ChannelChatScopeCommand(playerDataStorage, localChatStorage));
        addSubCommand(new AutoClaimCommand(playerDataStorage, playerAutoClaimStorage));
        addSubCommand(new ClaimAreaCommand(playerDataStorage, claimStorage));
        addSubCommand(new SetSpawnCommand(playerDataStorage, townStorage, regionStorage, nationStorage));
        addSubCommand(new MainHelpCommand(this));
        addSubCommand(new ShowMinimap(minimapManager));
        addSubCommand(new DepositCommand(playerDataStorage));
        addSubCommand(new TeleportCommand(playerDataStorage, fortStorage, teleportationRegister));
        addSubCommand(new TrustCommand(playerDataStorage));
        addSubCommand(new UntrustCommand(playerDataStorage));
        addSubCommand(new WikiLinkCommand(playerDataStorage));
    }

    @Override
    public String getName() {
        return "tan";
    }

}
