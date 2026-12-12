package org.leralix.tan.commands.player;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.leralix.lib.commands.PlayerSubCommand;
import org.leralix.lib.utils.ChatUtils;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Town;
import org.leralix.tan.data.territory.rank.RolePermission;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.lang.LangType;
import org.leralix.tan.storage.invitation.TownInviteDataStorage;
import org.leralix.tan.storage.stored.PlayerDataStorage;
import org.leralix.tan.storage.stored.TownStorage;
import org.leralix.tan.utils.text.StringUtil;
import org.leralix.tan.utils.text.TanChatUtils;

import java.util.ArrayList;
import java.util.List;

public class InvitePlayerCommand extends PlayerSubCommand {

    private final PlayerDataStorage playerDataStorage;
    private final TownStorage townStorage;

    private final TownInviteDataStorage townInviteDataStorage;

    public InvitePlayerCommand(
            PlayerDataStorage playerDataStorage,
            TownStorage townStorage,
            TownInviteDataStorage townInviteDataStorage
    ) {
        this.townInviteDataStorage = townInviteDataStorage;
        this.playerDataStorage = playerDataStorage;
        this.townStorage = townStorage;
    }

    @Override
    public String getName() {
        return "invite";
    }

    @Override
    public String getDescription() {
        return Lang.TOWN_INVITE_COMMAND_DESC.getDefault();
    }

    public int getArguments() {
        return 2;
    }

    @Override
    public String getSyntax() {
        return "/tan invite <playerName>";
    }

    @Override
    public List<String> getTabCompleteSuggestions(Player player, String lowerCase, String[] args) {
        List<String> suggestions = new ArrayList<>();
        if (args.length == 2) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                suggestions.add(p.getName());
            }
        }
        return suggestions;
    }

    @Override
    public void perform(Player player, String[] args) {
        if (args.length <= 1) {
            TanChatUtils.message(player, Lang.NOT_ENOUGH_ARGS_ERROR.getDefault());
            TanChatUtils.message(player, Lang.CORRECT_SYNTAX_INFO.get(getSyntax()).translateDefault());

        } else if (args.length == 2) {
            invite(player, args[1]);
        } else {
            TanChatUtils.message(player, Lang.TOO_MANY_ARGS_ERROR.getDefault());
            TanChatUtils.message(player, Lang.CORRECT_SYNTAX_INFO.get(getSyntax()).translateDefault());
        }
    }

    private void invite(Player player, String playerToInvite) {
        Player invite = Bukkit.getPlayer(playerToInvite);
        if (invite == null) {
            TanChatUtils.message(player, Lang.PLAYER_NOT_FOUND.translate(playerDataStorage.get(player).getLang()));
            return;
        }
        invite(player, invite);
    }

    /** Convida um jogador online para a cidade de quem convida. Também usado pelo menu de membros. */
    public void invite(Player player, Player invite) {
        ITanPlayer tanPlayer = playerDataStorage.get(player);
        Town townData = townStorage.get(tanPlayer);
        LangType langType = tanPlayer.getLang();

        if (townData == null) {
            TanChatUtils.message(player, Lang.PLAYER_NO_TOWN.translate(langType));
            return;
        }
        if (!townData.doesPlayerHavePermission(tanPlayer, RolePermission.INVITE_PLAYER)) {
            TanChatUtils.message(player, Lang.PLAYER_NO_PERMISSION.translate(langType));
            return;
        }

        if (townData.isFull()) {
            TanChatUtils.message(player, Lang.INVITATION_TOWN_FULL.translate(langType));
            return;
        }
        ITanPlayer inviteStat = playerDataStorage.get(invite);

        if (inviteStat.getTownId() != null) {
            if (inviteStat.getTownId().equals(townData.getID())) {
                TanChatUtils.message(tanPlayer, Lang.INVITATION_ERROR_PLAYER_ALREADY_IN_TOWN.get(invite.getName()));
                return;
            }
            TanChatUtils.message(tanPlayer, Lang.INVITATION_ERROR_PLAYER_ALREADY_HAVE_TOWN.get(
                    invite.getName(),
                    inviteStat.getTown().getName())
            );
            return;
        }

        townInviteDataStorage.addInvitation(invite.getUniqueId(), townData.getID());

        TanChatUtils.message(tanPlayer, Lang.INVITATION_SENT_SUCCESS.get(invite.getName()));

        TanChatUtils.message(inviteStat, Lang.INVITATION_RECEIVED_1.get(player.getName(), townData.getName()));
        ChatUtils.sendClickableCommand(invite, Lang.INVITATION_RECEIVED_2.translate(inviteStat.getLang()), "tan join " + StringUtil.removeSpaceChar(townData.getName()));
    }
}


