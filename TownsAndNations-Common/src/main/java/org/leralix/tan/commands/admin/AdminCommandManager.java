package org.leralix.tan.commands.admin;

import org.leralix.tan.economy.TreasuryService;
import org.leralix.tan.gui.cosmetic.IconManager;
import org.leralix.tan.storage.SudoPlayerStorage;
import org.leralix.tan.storage.ClaimBlacklistStorage;
import org.leralix.lib.commands.CommandManager;
import org.leralix.lib.commands.MainHelpCommand;
import org.leralix.tan.storage.stored.PlayerDataStorage;

public class AdminCommandManager extends CommandManager {

    public AdminCommandManager(PlayerDataStorage playerDataStorage, SudoPlayerStorage sudoPlayerStorage, ClaimBlacklistStorage claimBlacklistStorage, IconManager iconManager, TreasuryService treasuryService){
        super("tan.admin.commands");
        addSubCommand(new OpenAdminGUI(playerDataStorage));
        addSubCommand(new AddMoney(playerDataStorage, treasuryService));
        addSubCommand(new SetMoney(playerDataStorage, treasuryService));
        addSubCommand(new UnclaimAdminCommand(playerDataStorage));
        addSubCommand(new AddUpgradeAdminCommand(playerDataStorage));
        addSubCommand(new RemoveUpgradeAdminCommand(playerDataStorage));

        addSubCommand(new NameFilterAdminCommand());

        addSubCommand(new ReloadCommand(claimBlacklistStorage, iconManager));
        addSubCommand(new SudoPlayer(sudoPlayerStorage));
        addSubCommand(new MainHelpCommand(this));
    }

    @Override
    public String getName() {
        return "tanadmin";
    }


}
