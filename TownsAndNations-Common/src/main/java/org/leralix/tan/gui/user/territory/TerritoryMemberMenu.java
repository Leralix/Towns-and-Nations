package org.leralix.tan.gui.user.territory;

import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Nation;
import org.leralix.tan.data.territory.Region;
import org.leralix.tan.data.territory.Territory;
import org.leralix.tan.data.territory.Town;
import org.leralix.tan.data.territory.rank.RolePermission;
import org.leralix.tan.gui.IteratorGUI;
import org.leralix.tan.gui.common.ConfirmMenu;
import org.leralix.tan.gui.cosmetic.IconKey;
import org.leralix.tan.gui.cosmetic.type.IconBuilder;
import org.leralix.tan.gui.service.requirements.RankPermissionRequirement;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.storage.stored.PlayerDataStorage;
import org.leralix.tan.utils.economy.EconomyUtil;
import org.leralix.tan.utils.text.TanChatUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TerritoryMemberMenu extends IteratorGUI {

    private final Territory territoryData;

    public TerritoryMemberMenu(Player player, Territory territoryData) {
        super(player, getTitleFor(territoryData), 6);
        this.territoryData = territoryData;
        open();
    }

    private static Lang getTitleFor(Territory territoryData) {
        if (territoryData instanceof Town) {
            return Lang.HEADER_TOWN_MEMBERS;
        }
        if (territoryData instanceof Region) {
            return Lang.HEADER_REGION_MEMBERS;
        }
        if (territoryData instanceof Nation) {
            return Lang.HEADER_NATION_MEMBERS;
        }
        return Lang.HEADER_TOWN_MEMBERS;
    }

    @Override
    public void open() {

        iterator(getMemberList(), p -> territoryData.openMainMenu(player, tanPlayer));

        gui.setItem(6, 4, getManageRankButton());
        if (territoryData instanceof Town townData) {
            gui.setItem(6, 5, getManageApplicationsButton(townData));
            gui.setItem(6, 6, getInvitePlayerButton(townData));
        }
        gui.open(player);
    }

    private List<GuiItem> getMemberList() {

        List<GuiItem> players = new ArrayList<>();
        PlayerDataStorage playerDataStorage = TownsAndNations.getPlugin().getPlayerDataStorage();

        for (UUID playerUUID : territoryData.getOrderedPlayerIDList()) {
            OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(playerUUID);

            ITanPlayer playerToIterate = playerDataStorage.get(offlinePlayer);

            IconBuilder iconBuilder = iconManager.get(offlinePlayer)
                    .setName(offlinePlayer.getName())
                    .setDescription(
                            Lang.GUI_TOWN_MEMBER_DESC1.get(playerToIterate.getRank(territoryData).getColoredName()),
                            Lang.GUI_TOWN_MEMBER_DESC2.get(Double.toString(EconomyUtil.getBalance(playerToIterate)))
                    );

            if (territoryData instanceof Town townData) {
                addKickPlayerOption(townData, iconBuilder, playerToIterate, offlinePlayer);
            }
            players.add(iconBuilder.asGuiItem(player, langType));
        }
        return players;
    }

    private void addKickPlayerOption(Town townData, IconBuilder iconBuilder, ITanPlayer playerToIterate, OfflinePlayer offlinePlayer) {
        iconBuilder
                .setClickToAcceptMessage(
                        Lang.GUI_TOWN_MEMBER_DESC3
                )
                .setAction(event -> {
                            if (event.getClick() != ClickType.RIGHT) {
                                return;
                            }

                            if (!territoryData.doesPlayerHavePermission(tanPlayer, RolePermission.KICK_PLAYER)) {
                                TanChatUtils.message(player, Lang.PLAYER_NO_PERMISSION.translate(langType));
                                return;
                            }
                            if (territoryData.getRank(playerToIterate).isSuperiorTo(townData.getRank(tanPlayer))) {
                                TanChatUtils.message(player, Lang.PLAYER_NO_PERMISSION_RANK_DIFFERENCE.translate(langType));
                                return;
                            }
                            if (territoryData.isLeader(playerToIterate)) {
                                TanChatUtils.message(player, Lang.GUI_TOWN_MEMBER_CANT_KICK_LEADER.translate(langType));
                                return;
                            }
                            if (playerToIterate.getID().equals(tanPlayer.getID())) {
                                TanChatUtils.message(player, Lang.GUI_TOWN_MEMBER_CANT_KICK_YOURSELF.translate(langType));
                                return;
                            }

                            new ConfirmMenu(
                                    player,
                                    Lang.CONFIRM_PLAYER_KICKED.get(offlinePlayer.getName()),
                                    () -> {
                                        townData.kickPlayer(offlinePlayer);
                                        open();
                                    },
                                    this::open
                            );
                        }
                );
    }

    private GuiItem getManageRankButton() {
        return iconManager.get(IconKey.MANAGE_RANKS_ICON)
                .setName(Lang.GUI_TOWN_MEMBERS_MANAGE_ROLES.translate(langType))
                .setRequirements(new RankPermissionRequirement(territoryData, tanPlayer, RolePermission.MANAGE_RANKS))
                .setAction(p -> new TerritoryRanksMenu(player, territoryData).open())
                .asGuiItem(player, langType);
    }

    private GuiItem getInvitePlayerButton(Town townData) {
        return iconManager.get(IconKey.GUI_INVITE_PLAYER_ICON)
                .setName(Lang.GUI_INVITE_PLAYER_BUTTON.translate(langType))
                .setDescription(Lang.GUI_INVITE_PLAYER_BUTTON_DESC.get())
                .setRequirements(new RankPermissionRequirement(territoryData, tanPlayer, RolePermission.INVITE_PLAYER))
                .setAction(p -> new InvitePlayerMenu(player, townData, this))
                .asGuiItem(player, langType);
    }

    private GuiItem getManageApplicationsButton(Town townData) {
        return iconManager.get(IconKey.MANAGE_APPLICATIONS_ICON)
                .setName(Lang.GUI_TOWN_MEMBERS_MANAGE_APPLICATION.translate(langType))
                .setRequirements(new RankPermissionRequirement(territoryData, tanPlayer, RolePermission.INVITE_PLAYER))
                .setDescription(Lang.GUI_TOWN_MEMBERS_MANAGE_APPLICATION_DESC1.get(Integer.toString(townData.getPlayerJoinRequestSet().size())))
                .setAction(p -> new PlayerApplicationMenu(player, townData))
                .asGuiItem(player, langType);
    }
}
