package org.leralix.tan.commands.admin;

import org.leralix.tan.economy.TreasuryService;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.leralix.lib.commands.SubCommand;
import org.leralix.lib.data.SoundEnum;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.utils.economy.EconomyUtil;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.storage.stored.PlayerDataStorage;
import org.leralix.tan.utils.file.FileUtil;
import org.leralix.tan.utils.text.TanChatUtils;

import java.util.List;

public class SetMoney extends SubCommand {

    private final PlayerDataStorage playerDataStorage;

    private final TreasuryService treasuryService;

    public SetMoney(PlayerDataStorage playerDataStorage, TreasuryService treasuryService) {
        this.playerDataStorage = playerDataStorage;
        this.treasuryService = treasuryService;
    }

    @Override
    public String getName() {
        return "setmoney";
    }

    @Override
    public String getDescription() {
        return Lang.ADMIN_SET_PLAYER_MONEY_BALANCE.getDefault();
    }

    @Override
    public int getArguments() {
        return 2;
    }

    @Override
    public String getSyntax() {
        return "/tanadmin setmoney <player> <amount>";
    }

    public List<String> getTabCompleteSuggestions(CommandSender player, String lowerCase, String[] args) {
        return payPlayerSuggestion(args);
    }

    @Override
    public void perform(CommandSender player, String[] args) {
        if (args.length < 3) {
            TanChatUtils.message(player, Lang.NOT_ENOUGH_ARGS_ERROR, SoundEnum.NOT_ALLOWED);
            TanChatUtils.message(player, Lang.CORRECT_SYNTAX_INFO);
        } else if (args.length == 3) {
            ITanPlayer target = playerDataStorage.get(Bukkit.getOfflinePlayer(args[1]));
            setMoney(player, args, target);

        } else {
            TanChatUtils.message(player, Lang.TOO_MANY_ARGS_ERROR);
            TanChatUtils.message(player, Lang.CORRECT_SYNTAX_INFO.get(getSyntax()));
        }
    }

    void setMoney(CommandSender commandSender, String[] args, ITanPlayer target) {
        double amount;
        try {
            amount = Double.parseDouble(args[2]);
        } catch (NumberFormatException e) {
            TanChatUtils.message(commandSender, Lang.SYNTAX_ERROR_AMOUNT.get(getSyntax()));
            return;
        }

        double oldBalance = EconomyUtil.getBalance(target);
        EconomyUtil.setBalance(target, amount);
        treasuryService.recordAdminAdjustment(treasuryService.account(target), amount - oldBalance);

        TanChatUtils.message(commandSender, Lang.SET_MONEY_COMMAND_SUCCESS.get(Double.toString(amount), target.getNameStored()));
        FileUtil.addLineToHistory(Lang.HISTORY_ADMIN_SET_MONEY.get(commandSender.getName(), Double.toString(amount), target.getNameStored()));
    }
}