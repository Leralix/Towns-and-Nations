package org.leralix.tan.gui.user.territory;

import dev.triumphteam.gui.guis.GuiItem;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.leralix.tan.TownsAndNations;
import org.leralix.tan.commands.player.InvitePlayerCommand;
import org.leralix.tan.data.player.ITanPlayer;
import org.leralix.tan.data.territory.Town;
import org.leralix.tan.gui.BasicGui;
import org.leralix.tan.gui.IteratorGUI;
import org.leralix.tan.lang.Lang;
import org.leralix.tan.storage.stored.PlayerDataStorage;
import org.leralix.tan.utils.text.TanChatUtils;

import java.util.ArrayList;
import java.util.List;

/** Lista os jogadores online sem cidade; clicar em um deles envia o convite, como o comando /tan invite. */
public class InvitePlayerMenu extends IteratorGUI {

    private final Town townData;
    private final BasicGui returnMenu;

    public InvitePlayerMenu(Player player, Town townData, BasicGui returnMenu) {
        super(player, Lang.HEADER_INVITE_PLAYER, 6);
        this.townData = townData;
        this.returnMenu = returnMenu;
        open();
    }

    @Override
    public void open() {
        List<GuiItem> candidates = getCandidates();
        iterator(candidates, p -> returnMenu.open());
        if (candidates.isEmpty()) {
            TanChatUtils.message(player, Lang.GUI_INVITE_PLAYER_NONE.translate(langType));
        }
        gui.open(player);
    }

    private List<GuiItem> getCandidates() {
        PlayerDataStorage playerDataStorage = TownsAndNations.getPlugin().getPlayerDataStorage();
        List<GuiItem> items = new ArrayList<>();
        for (Player candidate : Bukkit.getOnlinePlayers()) {
            ITanPlayer candidateData = playerDataStorage.get(candidate);
            if (candidate.getUniqueId().equals(player.getUniqueId()) || candidateData.getTownId() != null) {
                continue;
            }
            items.add(iconManager.get(candidate)
                    .setName(candidate.getName())
                    .setClickToAcceptMessage(Lang.GUI_INVITE_PLAYER_BUTTON)
                    .setAction(event -> {
                        event.setCancelled(true);
                        new InvitePlayerCommand(playerDataStorage, TownsAndNations.getPlugin().getTownStorage(), TownsAndNations.getPlugin().getTownInviteDataStorage())
                                .invite(player, candidate);
                        returnMenu.open();
                    })
                    .asGuiItem(player, langType));
        }
        return items;
    }
}
